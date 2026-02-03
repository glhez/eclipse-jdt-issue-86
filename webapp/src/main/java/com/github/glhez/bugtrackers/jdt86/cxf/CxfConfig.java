package com.github.glhez.bugtrackers.jdt86.cxf;

import org.apache.cxf.bus.spring.SpringBus;
import org.apache.cxf.endpoint.Server;
import org.apache.cxf.jaxws.JaxWsServerFactoryBean;
import org.springframework.beans.factory.DisposableBean;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.ImportResource;

@Configuration
@ImportResource({ "classpath:/META-INF/cxf/cxf.xml", "classpath:/META-INF/cxf/cxf-servlet.xml" })
public class CxfConfig {

  @Bean
  ServerWrapper jaxWsServerFactoryBean(@Qualifier("cxf") final SpringBus bus) {
    var factoryBean = new JaxWsServerFactoryBean();
    factoryBean.setServiceClass(SampleJaxwsService.class);
    factoryBean.setServiceBean(new SampleJaxwsService());
    factoryBean.setAddress("/soap");
    factoryBean.setBus(bus);

    return new ServerWrapper(factoryBean.create());
  }

  static record ServerWrapper(Server server) implements InitializingBean, DisposableBean {
    @Override
    public void destroy() throws Exception {
      server.destroy();
    }

    @Override
    public void afterPropertiesSet() throws Exception {
      server.start();
    }

  }
}
