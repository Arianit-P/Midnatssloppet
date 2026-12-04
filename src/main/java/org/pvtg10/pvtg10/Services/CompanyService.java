package org.pvtg10.pvtg10.Services;

import jakarta.transaction.Transactional;
import org.pvtg10.pvtg10.Models.Company;
import org.pvtg10.pvtg10.Models.Session;
import org.pvtg10.pvtg10.Repositorys.CompanyRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class CompanyService {

    final private CompanyRepository companyRepository;

    @Autowired
    public CompanyService(CompanyRepository companyRepository){
        this.companyRepository = companyRepository;
    }

    public List<Company> getAllCompanies() {
        Iterable<Company> companiesIterable = companyRepository.findAll();
        List<Company> companiesList = new ArrayList<>();
        companiesIterable.forEach(companiesList::add);
        return companiesList;
    }

    public Optional<Company> getCompanyById(Long id) {
        return companyRepository.findById(id);
    }
    
    public Company addCompany(String name){
        Company company = new Company();
        company.setName(name);

        return companyRepository.save(company);
    }

    public void saveCompany(Company company){
        companyRepository.save(company);
    }

    @Transactional
    public Company addSessionToCompany(Long companyId, Session session) {
        Company company = companyRepository.findById(companyId)
                .orElseThrow(() -> new RuntimeException("Company not found"));
        session.setCompany(company);
        if (company.getSessions() == null) {
            company.setSessions(new ArrayList<>());
        }
        company.getSessions().add(session);
        return companyRepository.save(company);
    }
    public void setLocation(Long companyID, float latitude, float longitude){
        Company company = companyRepository.findById(companyID)
                .orElseThrow(() -> new RuntimeException("Company not found"));
        company.setLocation(longitude,latitude);
    }
}