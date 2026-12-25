package org.Nikhil;

import org.Nikhil.Config.WebConfig;
import org.apache.catalina.Context;
import org.apache.catalina.LifecycleException;
import org.apache.catalina.Wrapper;
import org.apache.catalina.startup.Tomcat;
import org.springframework.web.context.support.AnnotationConfigWebApplicationContext;
import org.springframework.web.servlet.DispatcherServlet;

import java.io.File;

public class Main {
    public static void main(String[] args) throws LifecycleException {
        Tomcat tomcat = new Tomcat();
        tomcat.setPort(8080);
        tomcat.getConnector();

        File docBaseFile = new File("src/main/webapp");
        if (!docBaseFile.exists() && !docBaseFile.mkdirs()) {
            throw new IllegalStateException("Could not create docBase: " + docBaseFile.getAbsolutePath());
        }

        Context context = tomcat.addContext("", docBaseFile.getAbsolutePath());

        AnnotationConfigWebApplicationContext springContext =
                new AnnotationConfigWebApplicationContext();
        springContext.register(WebConfig.class);
        springContext.setServletContext(context.getServletContext());
        springContext.refresh();

        DispatcherServlet dispatcherServlet = new DispatcherServlet(springContext);
        Wrapper wrapper = Tomcat.addServlet(context, "dispatcherServlet", dispatcherServlet);
        wrapper.setLoadOnStartup(1);
        context.addServletMappingDecoded("/", "dispatcherServlet");

        tomcat.start();
        System.out.println("Tomcat started on port 8080");
        tomcat.getServer().await();
    }
}
