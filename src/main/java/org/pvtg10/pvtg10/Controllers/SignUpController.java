package org.pvtg10.pvtg10.Controllers;


import org.pvtg10.pvtg10.Models.Company;
import org.pvtg10.pvtg10.Services.CompanyService;
import org.pvtg10.pvtg10.Services.SignUpService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/signup")
public class SignUpController {

    private final SignUpService signUpService;

    @Autowired
    public SignUpController(SignUpService signUpService){
        this.signUpService = signUpService;
    }

    @GetMapping("/company")
    public String showAddForm(Model model) {
        model.addAttribute("company", new Company());
        return "add-company";
    }

    @PostMapping("/company")
    public String addCompany(@ModelAttribute Company company, Model model) {
        signUpService.registerCompany(company);
        model.addAttribute("successMessage", "Company has been added successfully!");
        return "add-company";
    }
}
