package org.pvtg10.pvtg10.Controllers;


import java.util.List;

import org.pvtg10.pvtg10.Models.Company;
import org.pvtg10.pvtg10.Services.CompanyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(value ="/company")
public class CompanyController {


    private final CompanyService companyService;

    @Autowired
    public CompanyController(CompanyService companyService){
        this.companyService = companyService;
    }

    @PostMapping(value = "/add")
    public @ResponseBody String addCompany(@RequestParam(name = "name") String name) {
        companyService.addCompany(name);
        return "Company Added";
    }
    @PostMapping(value = "/setlocation/{companyID}")
    public @ResponseBody String setLocation
            (@RequestParam(name = "longitude") Float longitude, @RequestParam(name = "latitude") Float latitude ,
             @RequestParam(name = "distance") Float distance ,@PathVariable Long companyID)
    {
        companyService.setLocation(companyID,latitude,longitude);
        return "location added";
    }
    @GetMapping("/companies")
    public List<Company> getAllCompanies() {
        return companyService.getAllCompanies();
    }

    @GetMapping("/{id}")
    public Company getCompanyById(@PathVariable Long id) {
        return companyService.getCompanyById(id)
                .orElseThrow(() -> new RuntimeException("Company not found"));
    }
}
