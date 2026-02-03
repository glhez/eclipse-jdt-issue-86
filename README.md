# README

This project tries to reproduce [jdt (debug?) issue 86](https://github.com/eclipse-jdt/eclipse.jdt.debug/issues/86): in certain case Eclipse is **unable** to resolve correctly a project for a stacktrace of a running JVM.

In such case, it is not possible to:

1. Watch (or evaluate) expressions
2. Use conditionals breakpoints
3. Use trace breakpoints
4. Navigate using the breadcrumb

(1) The variable view or howering a variable can sometime replace the watch/evaluate.

(2) and (3) makes debugging session quite a hell: you basically can't filter anything because Eclipse is unable to evaluate anything. Worse: Eclipse will display a popup each time the breakpoint is encountered, the popup indicate it could not find a project to evaluate the

(4) the breadcrumb is broken: it ends with the method.
And the Editor is **not** the same as opening another using _Open Type_ (<kbd>Ctrl + Shift + T</kbd>).

## Test Environment

- Windows 11 25H2
- Eclipse 2025-12 (4.38.0)

## Plugins

Reproducing the issue require a bit of a setup: either use Eclipse Java EE edition (starting from 2025-09 but this issue is quite old), either ensure the following feature / plugins are installed

- JST Server Adapters Extensions (Apache Tomcat) (`org.eclipse.jst.server_adapters.ext.feature.feature.group`)
- Eclipse Web Develeloper Tools (`org.eclipse.wst.web_ui.feature.feature.group`)
- m2e-wtp - MAven Integration for Eclipse (`org.eclipse.m2e.wtp.feature.feature.group` from <https://download.eclipse.org/technology/m2e/m2e-wtp/releases/latest>)

## Tomcat Installation

Open the _Servers_ view, either via <kbd>Alt + Shift + Q, Q</kbd>

- Open **W**indow menu (<kbd>Alt + W</kbd> on Windows)
- Then _Show **V**iew_ (<kbd>Alt + V</kbd>)
- Then _**O**thers_ (<kbd>Alt + O</kbd>)
- Look for _Servers_

There should be no server: simply create a _Tomcat v11.0 Server_: the version does not really matter.

Once Tomcat is configured, double click on the server in the _Servers_ view and configure _Timeouts_: make sure the **Start** timeout is set to 600s.

## Project Import

- From the menu, _File > Import_ then _Existing Maven projects_
- Import all projects especially `jdt86.debug-webapp` and `jdt86.debug-jaxb`
- Add the `jdt86.debug-webapp` WAR project to Tomcat

## Breakpoint Setting

- Search for `org.apache.cxf.endpoint.ServerImpl`
- Add a breakpoint near `LOG.fine("Server is starting.");` in the `start` method: make it conditional and use `System.out.println("XXX")`

## Reproducing

- Start Tomcat in debug
- Wait for Eclipse to open the `ServerImpl` class
- Ensure you enable _Show In Breakcrumb_ (<kbd>Alt + Shift + B</kbd>): the whole issue is **not** related to this but is a visual marker as when Eclipse will fails resolving the debug context.
- Create an expression: anything would be valid
  - `System.out.println(this)` works: it will return `null` or produce a compilation error outside an instance method.
  - `System.out.printnl();` works: it will produce a compilation error.
  - When the _Value_ column is empty for the expression, this means Eclipse **failed** to resolve a context.
  - When Eclipse fails to resolve a context, it won't be able to **conditionally** break or trace.

Navigate the backtrace

- the ❌ indicate an issue with watching expression
- ✅ when it is ok.

`Thread [main] (Suspended (breakpoint at line 127 in org.apache.cxf.endpoint.ServerImpl))`

- `owns: org.apache.catalina.core.StandardContext  (id=79)`
- `owns: org.apache.catalina.core.StandardHost  (id=80)`
- `owns: org.apache.catalina.core.StandardEngine  (id=81)`
- `owns: org.apache.catalina.core.StandardService  (id=82)`
- `owns: org.apache.catalina.core.StandardServer  (id=83)`
- ❌ `org.apache.cxf.endpoint.ServerImpl.start() line: 127`
  - ❌ Eclipse fails evaluating the breakpoint condition due to missing project
  - double click on the trace open an Editor whose name is `ServerImpl.java` located in `M2_REPO/org/apache/cxf/cxf-core/4.1.4/cxf-core-4.1.4-sources.jar/org/apache/cxf/endpoint/ServerImpl.java`: **not** the same as opening `org.apache.cxf.endpoint.ServerImpl` via Open Type or double clicking on the breakpoint.
  - inspecting `bindingFactory` (hovering) works (or via _Variables_ view)
  - create watch expression `bindingFactory`: fails
- ❌ `org.apache.cxf.jaxws.JaxWsServerFactoryBean(org.apache.cxf.frontend.ServerFactoryBean).create() line: 220`
  - inspecting `server` (hovering) works (or via _Variables_ view)
  - create watch expression `server`: fails
- ❌ `org.apache.cxf.jaxws.JaxWsServerFactoryBean.create() line: 210`
  - inspecting `orig` (hovering) works (or via _Variables_ view)
  - create watch expression `orig`: fails
- ✅ `com.github.glhez.bugtrackers.jdt86.cxf.CxfConfig$$SpringCGLIB$$0(com.github.glhez.bugtrackers.jdt86.cxf.CxfConfig).jaxWsServerFactoryBean(org.apache.cxf.bus.spring.SpringBus) line: 25`
- ❌ `com.github.glhez.bugtrackers.jdt86.cxf.CxfConfig$$SpringCGLIB$$0.CGLIB$jaxWsServerFactoryBean$0(org.apache.cxf.bus.spring.SpringBus) line: not available`
  - inspecting `arg0` via _Variables_ view works
  - create watch expression `arg0`: fails
- ❌ `com.github.glhez.bugtrackers.jdt86.cxf.CxfConfig$$SpringCGLIB$$FastClass$$1.invoke(int, java.lang.Object, java.lang.Object[]) line: not available`
- ✅ `org.springframework.cglib.proxy.MethodProxy.invokeSuper(java.lang.Object, java.lang.Object[]) line: 258`
- ✅ `org.springframework.context.annotation.ConfigurationClassEnhancer$BeanMethodInterceptor.intercept(java.lang.Object, java.lang.reflect.Method, java.lang.Object[], org.springframework.cglib.proxy.MethodProxy) line: 400`
- ❌ `com.github.glhez.bugtrackers.jdt86.cxf.CxfConfig$$SpringCGLIB$$0.jaxWsServerFactoryBean(org.apache.cxf.bus.spring.SpringBus) line: not available`
- ❌ `java.lang.invoke.LambdaForm$DMH.0x000000003d204400.invokeVirtual(java.lang.Object, java.lang.Object, java.lang.Object) line: not available`
- ❌ `java.lang.invoke.LambdaForm$MH.0x000000003d29d000.invoke(java.lang.Object, java.lang.Object, java.lang.Object) line: not available`
- ❌ `java.lang.invoke.Invokers$Holder.invokeExact_MT(java.lang.Object, java.lang.Object, java.lang.Object, java.lang.Object) line: not available`
- ❌ `jdk.internal.reflect.DirectMethodHandleAccessor.invokeImpl(java.lang.Object, java.lang.Object[]) line: 155`
- ❌ `jdk.internal.reflect.DirectMethodHandleAccessor.invoke(java.lang.Object, java.lang.Object[]) line: 104`
- ❌ `java.lang.reflect.Method.invoke(java.lang.Object, java.lang.Object...) line: 565`
- ✅ `org.springframework.beans.factory.support.SimpleInstantiationStrategy.lambda$instantiate$0(java.lang.reflect.Method, java.lang.Object, java.lang.Object[], org.springframework.beans.factory.support.RootBeanDefinition, org.springframework.beans.factory.BeanFactory) line: 172`
  - inspecting `factoryMethod` via _Variables_ view works
  - create watch expression `factoryMethod`: works
- `org.springframework.beans.factory.support.SimpleInstantiationStrategy$$Lambda.0x000000003d29a088.get() line: not available [local variables unavailable]`
- `org.springframework.beans.factory.support.SimpleInstantiationStrategy.instantiateWithFactoryMethod(java.lang.reflect.Method, java.util.function.Supplier<T>) line: 89`
  - inspecting `instanceSupplier` via _Variables_ view works
  - create watch expression `instanceSupplier`: works
- (...)

