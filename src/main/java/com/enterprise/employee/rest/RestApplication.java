package com.enterprise.employee.rest;

import javax.ws.rs.ApplicationPath;
import org.glassfish.jersey.server.ResourceConfig;

@ApplicationPath("/api")
public class RestApplication extends ResourceConfig {

    public RestApplication() {
        // Scan for resources and providers (including our JacksonConfig)
        packages("com.enterprise.employee.rest", "com.enterprise.employee.config");
    }
}
