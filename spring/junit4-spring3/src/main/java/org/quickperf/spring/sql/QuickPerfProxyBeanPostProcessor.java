/*
 * SPDX-License-Identifier: Apache-2.0
 * Copyright 2019-present the original author or authors.
 */
package org.quickperf.spring.sql;

import net.ttddyy.dsproxy.support.ProxyDataSource;
import org.aopalliance.intercept.MethodInterceptor;
import org.aopalliance.intercept.MethodInvocation;
import org.quickperf.sql.config.QuickPerfSqlDataSourceBuilder;
import org.quickperf.sql.config.library.QuickPerfProxyDataSource;
import org.springframework.aop.framework.ProxyFactory;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.core.PriorityOrdered;
import org.springframework.util.ReflectionUtils;

import javax.sql.DataSource;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

// Inspiration from https://blog.arnoldgalovics.com/configuring-a-datasource-proxy-in-spring-boot/
// and https://github.com/gavlyukovskiy/spring-boot-data-source-decorator

// Implements PriorityOrdered (not Ordered) so this BeanPostProcessor is registered before any
// Ordered BeanPostProcessor that depends on the DataSource. Spring instantiates PriorityOrdered
// bean post-processors first.

// Declare this bean with a static @Bean method or in XML. A @Bean method must declare
// QuickPerfProxyBeanPostProcessor as its return type, because Spring looks for PriorityOrdered on
// that type before creating the bean. With a non-static @Bean method, Spring creates the declaring
// @Configuration class before registering the bean post-processors that handle @Autowired, @Value
// and @PostConstruct, so these are ignored there.
/**
 * Spring bean post-processor that wraps each {@code DataSource} bean in a proxy recording the SQL statements, so that
 * the QuickPerf SQL annotations can check them. It does not wrap a {@code DataSource} bean built with
 * {@code QuickPerfSqlDataSourceBuilder}, whose SQL statements are already recorded.
 * <p>
 * Declare it in the test context with a static {@code @Bean} method whose declared return type is
 * {@code QuickPerfProxyBeanPostProcessor}, or in XML with
 * {@code <bean class="org.quickperf.spring.sql.QuickPerfProxyBeanPostProcessor"/>}.
 */
public class QuickPerfProxyBeanPostProcessor implements BeanPostProcessor, PriorityOrdered {

    @Override
    public Object postProcessBeforeInitialization(Object bean, String beanName) {
        return bean;
    }

    @Override
    public Object postProcessAfterInitialization(Object bean, String beanName) {
        addWebRequestListenerToAProxyBuiltByTheUser(bean);
        if (bean instanceof DataSource && !isAQuickPerfProxy(bean)) {
            final ProxyFactory factory = new ProxyFactory(bean);
            factory.setProxyTargetClass(true);
            factory.addAdvice(new ProxyDataSourceInterceptor((DataSource) bean));
            return factory.getProxy();
        }
        return bean;
    }

    // Users can build the QuickPerf proxy themselves, by calling QuickPerfSqlDataSourceBuilder in a DataSource bean
    // method. This class then keeps their proxy and does not build another one. The builder does not depend on Spring, so
    // their proxy has no WebRequestListener: it is added here. Without it, @ExpectJdbcBatching would count the SQL
    // statements of two web requests together.
    private static void addWebRequestListenerToAProxyBuiltByTheUser(Object bean) {
        if (isAQuickPerfProxy(bean)) {
            ((QuickPerfProxyDataSource) bean).addListener(new WebRequestListener());
        }
    }

    // Built with QuickPerfSqlDataSourceBuilder, for example in a DataSource bean method:
    // the queries going through it are recorded.
    private static boolean isAQuickPerfProxy(Object bean) {
        return bean instanceof QuickPerfProxyDataSource;
    }

    @Override
    public int getOrder() {
        return PriorityOrdered.LOWEST_PRECEDENCE - 1;
    }

    private static class ProxyDataSourceInterceptor implements MethodInterceptor {

        private final DataSource datasourceProxy;

        public ProxyDataSourceInterceptor(final DataSource dataSource) {
            ProxyDataSource proxyDataSource =
                    QuickPerfSqlDataSourceBuilder.aDataSourceBuilder()
                    .buildProxy(dataSource);
            // For a proxy built by the user, see addWebRequestListenerToAProxyBuiltByTheUser
            proxyDataSource.addListener(new WebRequestListener());
            this.datasourceProxy = proxyDataSource;
        }

        @Override
        public Object invoke(final MethodInvocation invocation) throws Throwable {
            Method proxyMethod = ReflectionUtils.findMethod( this.datasourceProxy.getClass()
                                                           , invocation.getMethod().getName());
            if (proxyMethod != null) {
                // Unwrapped so that the caller gets what the DataSource threw, such as an SQLException.
                try {
                    return proxyMethod.invoke(this.datasourceProxy, invocation.getArguments());
                }
                catch (InvocationTargetException e) {
                    throw e.getTargetException();
                }
            }
            return invocation.proceed();
        }
    }

}
