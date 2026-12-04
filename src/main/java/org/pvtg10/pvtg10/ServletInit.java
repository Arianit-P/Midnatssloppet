package org.pvtg10.pvtg10;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;

public class ServletInit extends SpringBootServletInitializer {

        @Override
        protected SpringApplicationBuilder configure(SpringApplicationBuilder builder) {
            return builder.sources(PvtG10Application.class);
        }

        public static void main(String[] args) {
            SpringApplication.run(PvtG10Application.class, args);
        }


}
