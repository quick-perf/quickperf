/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.quarkus.sql.deployment;

import org.jboss.logging.Logger;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;

/**
 * Makes each public instance method of the Agroal pool returning a {@link java.sql.Connection} return the QuickPerf
 * proxy of the connection: getConnection(), getConnection(String, String), and getReadOnlyConnection() since
 * Agroal 3.0, without naming them.
 */
final class AgroalPoolVisitor extends ClassVisitor {

    static final String AGROAL_POOL_DATA_SOURCE = "io.agroal.pool.DataSource";

    static final String QUICK_PERF_CONNECTIONS = "org/quickperf/quarkus/sql/QuickPerfConnections";

    static final String PROXY_METHOD = "proxy";

    static final String PROXY_METHOD_DESCRIPTOR = "(Ljava/sql/Connection;)Ljava/sql/Connection;";

    private static final Logger LOGGER = Logger.getLogger(AgroalPoolVisitor.class);

    private static final String RETURNS_A_CONNECTION = ")Ljava/sql/Connection;";

    private final String agroalVersion;

    private int numberOfProxiedMethods;

    AgroalPoolVisitor(ClassVisitor classVisitor, String agroalVersion) {
        super(Opcodes.ASM9, classVisitor);
        this.agroalVersion = agroalVersion;
    }

    @Override
    public MethodVisitor visitMethod(int access, String name, String descriptor, String signature, String[] exceptions) {
        MethodVisitor methodVisitor = super.visitMethod(access, name, descriptor, signature, exceptions);
        boolean publicInstanceMethod = (access & Opcodes.ACC_PUBLIC) != 0 && (access & Opcodes.ACC_STATIC) == 0;
        if (!publicInstanceMethod || !descriptor.endsWith(RETURNS_A_CONNECTION)) {
            return methodVisitor;
        }
        numberOfProxiedMethods++;
        LOGGER.debugf("QuickPerf proxies the connections returned by %s.%s%s", AGROAL_POOL_DATA_SOURCE, name, descriptor);
        return new ConnectionProxyingMethodVisitor(methodVisitor);
    }

    @Override
    public void visitEnd() {
        if (numberOfProxiedMethods == 0) {
            // Without this check, QuickPerf would silently record no SQL statement
            throw new IllegalStateException(
                    "[QUICK PERF] quick-perf-sql-quarkus cannot record the SQL statements of this application:"
                  + " the class " + AGROAL_POOL_DATA_SOURCE + " of agroal-pool " + agroalVersion
                  + " has no public method returning a java.sql.Connection. This Agroal version is not supported."
                  + " The supported Quarkus versions are listed on https://github.com/quick-perf/doc/wiki/Quarkus");
        }
        super.visitEnd();
    }

    private static final class ConnectionProxyingMethodVisitor extends MethodVisitor {

        private ConnectionProxyingMethodVisitor(MethodVisitor methodVisitor) {
            super(Opcodes.ASM9, methodVisitor);
        }

        // The returned connection is on top of the operand stack: replace it with its proxy
        @Override
        public void visitInsn(int opcode) {
            if (opcode == Opcodes.ARETURN) {
                super.visitMethodInsn(Opcodes.INVOKESTATIC, QUICK_PERF_CONNECTIONS, PROXY_METHOD, PROXY_METHOD_DESCRIPTOR
                                    , false);
            }
            super.visitInsn(opcode);
        }

    }

}
