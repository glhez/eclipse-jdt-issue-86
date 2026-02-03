package com.github.glhez.bugtrackers.jdt86.cxf;

import com.github.glhez.bugtrackers.jdt86.jaxb.RandomType1;

import jakarta.jws.WebMethod;
import jakarta.jws.WebParam;
import jakarta.jws.WebService;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlSeeAlso;

@WebService(name = "sample", targetNamespace = "http://glhez.github.com/eclipse-jdt-issue-86.git/jaxws")
@XmlSeeAlso(com.github.glhez.bugtrackers.jdt86.jaxb.ObjectFactory.class)
public class SampleJaxwsService {

  @XmlElement(required = true, nillable = false)
  @WebMethod(operationName = "acme")
  public String test(
      @XmlElement(required = true, nillable = false) @WebParam(name = "param0") final RandomType1 info,
      @XmlElement(required = true, nillable = false) @WebParam(name = "param1") final String code) {
    return """
        param0 : %s
        param1 : %s
        """.formatted(info, code);
  }
}
