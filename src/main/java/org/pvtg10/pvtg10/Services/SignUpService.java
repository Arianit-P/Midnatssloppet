package org.pvtg10.pvtg10.Services;

import org.pvtg10.pvtg10.Models.Company;
import org.pvtg10.pvtg10.Repositorys.CompanyRepository;
import org.pvtg10.pvtg10.Repositorys.SessionRepository;
import org.pvtg10.pvtg10.Repositorys.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Random;

@Service
public class SignUpService {

    final private CompanyRepository companyRepository;
    final private UserRepository userRepository;

    @Autowired
    public SignUpService(UserRepository userRepository, CompanyRepository companyRepository){
        this.userRepository = userRepository;
        this.companyRepository = companyRepository;
    }


    public void registerCompany(Company company){
        String registerCode = generateCode();
        company.setRegistrationCode(registerCode);
        companyRepository.save(company);
    }

    private String generateCode() {
        String temp;
        do {
            String alphaNumericString = "ABCDEFGHIJKLMNOPQRSTUVWXYZ"
                    + "0123456789"
                    + "abcdefghijklmnopqrstuvxyz";
            StringBuilder sb = new StringBuilder();
            Random random = new Random();

            for (int i = 0; i < 4; i++) {
                int index = random.nextInt(alphaNumericString.length());
                sb.append(alphaNumericString.charAt(index)); // Append a random character from the string
            }
            temp = sb.toString();
        } while (companyRepository.existsByRegistrationCode(temp));
        return temp;
    }
}
