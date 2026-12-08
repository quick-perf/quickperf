/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.quarkus.sql.deployment;

import org.junit.jupiter.api.Test;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;

public class AgroalPoolVisitorTest {

    private static final String CONNECTION_RETURNING_DESCRIPTOR = "()Ljava/sql/Connection;";

    @Test
    public void should_return_the_quickperf_proxy_of_the_connections_of_the_agroal_pool() throws IOException {

        // GIVEN
        byte[] agroalPool = readClass(AgroalPoolVisitor.AGROAL_POOL_DATA_SOURCE);

        // WHEN
        ClassNode transformedPool = transform(agroalPool);

        // THEN
        List<String> methodsReturningAConnection = new ArrayList<>();
        for (MethodNode method : transformedPool.methods) {
            if (isPublicInstanceMethod(method) && method.desc.endsWith(")Ljava/sql/Connection;")) {
                methodsReturningAConnection.add(method.name + method.desc);
                assertThat(eachReturnIsPrecededByTheProxyCall(method)).as(method.name + method.desc).isTrue();
            }
        }
        assertThat(methodsReturningAConnection).contains("getConnection()Ljava/sql/Connection;"
                                                       , "getConnection(Ljava/lang/String;Ljava/lang/String;)Ljava/sql/Connection;");

    }

    @Test
    public void should_only_transform_the_public_instance_methods_returning_a_connection() {

        // GIVEN
        ClassWriter classWriter = aClassWriter();
        addMethod(classWriter, Opcodes.ACC_PUBLIC, "getConnection", CONNECTION_RETURNING_DESCRIPTOR);
        addMethod(classWriter, Opcodes.ACC_PROTECTED, "getProtectedConnection", CONNECTION_RETURNING_DESCRIPTOR);
        addMethod(classWriter, Opcodes.ACC_PUBLIC | Opcodes.ACC_STATIC, "getStaticConnection", CONNECTION_RETURNING_DESCRIPTOR);
        addMethod(classWriter, Opcodes.ACC_PUBLIC, "getObject", "()Ljava/lang/Object;");
        classWriter.visitEnd();

        // WHEN
        ClassNode transformedClass = transform(classWriter.toByteArray());

        // THEN
        for (MethodNode method : transformedClass.methods) {
            boolean proxyCalled = callsTheProxy(method);
            assertThat(proxyCalled).as(method.name).isEqualTo("getConnection".equals(method.name));
        }

    }

    @Test
    public void should_fail_with_the_agroal_version_if_the_pool_has_no_public_method_returning_a_connection() {

        // GIVEN
        ClassWriter classWriter = aClassWriter();
        addMethod(classWriter, Opcodes.ACC_PUBLIC, "getObject", "()Ljava/lang/Object;");
        classWriter.visitEnd();
        byte[] poolWithoutConnection = classWriter.toByteArray();

        // WHEN
        Throwable throwable = catchThrowable(() -> transform(poolWithoutConnection, "9.9.9"));

        // THEN
        assertThat(throwable).isInstanceOf(IllegalStateException.class);
        assertThat(throwable.getMessage()).contains("[QUICK PERF]")
                                          .contains(AgroalPoolVisitor.AGROAL_POOL_DATA_SOURCE)
                                          .contains("agroal-pool 9.9.9")
                                          .contains("has no public method returning a java.sql.Connection");

    }

    private static ClassNode transform(byte[] classBytes) {
        return transform(classBytes, "test");
    }

    private static ClassNode transform(byte[] classBytes, String agroalVersion) {
        ClassNode transformedClass = new ClassNode();
        new ClassReader(classBytes).accept(new AgroalPoolVisitor(transformedClass, agroalVersion), 0);
        return transformedClass;
    }

    private static boolean eachReturnIsPrecededByTheProxyCall(MethodNode method) {
        for (AbstractInsnNode instruction : method.instructions) {
            if (instruction.getOpcode() == Opcodes.ARETURN && !isTheProxyCall(instruction.getPrevious())) {
                return false;
            }
        }
        return true;
    }

    private static boolean callsTheProxy(MethodNode method) {
        for (AbstractInsnNode instruction : method.instructions) {
            if (isTheProxyCall(instruction)) {
                return true;
            }
        }
        return false;
    }

    private static boolean isTheProxyCall(AbstractInsnNode instruction) {
        if (!(instruction instanceof MethodInsnNode) || instruction.getOpcode() != Opcodes.INVOKESTATIC) {
            return false;
        }
        MethodInsnNode methodCall = (MethodInsnNode) instruction;
        return AgroalPoolVisitor.QUICK_PERF_CONNECTIONS.equals(methodCall.owner)
            && AgroalPoolVisitor.PROXY_METHOD.equals(methodCall.name)
            && AgroalPoolVisitor.PROXY_METHOD_DESCRIPTOR.equals(methodCall.desc);
    }

    private static boolean isPublicInstanceMethod(MethodNode method) {
        return (method.access & Opcodes.ACC_PUBLIC) != 0 && (method.access & Opcodes.ACC_STATIC) == 0;
    }

    private static ClassWriter aClassWriter() {
        ClassWriter classWriter = new ClassWriter(ClassWriter.COMPUTE_MAXS);
        classWriter.visit(Opcodes.V17, Opcodes.ACC_PUBLIC, "io/agroal/pool/DataSource", null, "java/lang/Object", null);
        return classWriter;
    }

    // A method returning null
    private static void addMethod(ClassWriter classWriter, int access, String name, String descriptor) {
        MethodVisitor method = classWriter.visitMethod(access, name, descriptor, null, null);
        method.visitCode();
        method.visitInsn(Opcodes.ACONST_NULL);
        method.visitInsn(Opcodes.ARETURN);
        method.visitMaxs(0, 0);
        method.visitEnd();
    }

    private static byte[] readClass(String className) throws IOException {
        String resource = className.replace('.', '/') + ".class";
        try (InputStream classStream = AgroalPoolVisitorTest.class.getClassLoader().getResourceAsStream(resource)) {
            assertThat(classStream).as(resource).isNotNull();
            return classStream.readAllBytes();
        }
    }

}
