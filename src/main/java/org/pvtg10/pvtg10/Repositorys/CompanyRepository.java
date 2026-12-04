package org.pvtg10.pvtg10.Repositorys;

import org.pvtg10.pvtg10.Models.Company;
import org.springframework.data.repository.CrudRepository;

public interface CompanyRepository extends CrudRepository<Company, Long> {


    boolean existsByRegistrationCode(String code);

}