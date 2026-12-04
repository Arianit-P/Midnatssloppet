package org.pvtg10.pvtg10;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.bind.annotation.CrossOrigin;

@SpringBootApplication
@CrossOrigin
public class PvtG10Application{

    public static void main(String[] args) {
        SpringApplication.run(PvtG10Application.class, args);
    }

}
