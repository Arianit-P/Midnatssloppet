package org.pvtg10.pvtg10.Controllers;

import org.pvtg10.pvtg10.Models.Company;
import org.pvtg10.pvtg10.Services.CompanyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("old/companies")
public class CompaniesController {

    @Autowired
    private CompanyService companyService;

    @GetMapping("/add")
    public String showAddForm(Model model) {
        model.addAttribute("company", new Company());
        return "add-company";
    }

    @PostMapping("/add")
    public String addCompany(@ModelAttribute Company company, Model model) {
        companyService.saveCompany(company);
        model.addAttribute("successMessage", "Company has been added successfully!");
        return "add-company";
    }
}
