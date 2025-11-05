
package com.weaponslink.web;
import com.weaponslink.model.Profile;
import com.weaponslink.service.ProfilesService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller 
public class ProfileController {
  private final ProfilesService service;
  
  public ProfileController(ProfilesService s) {
    this.service = s;
  }
  
  @GetMapping("/") 
  public String home() {
    // Redirigir directamente al perfil de Mónica Hernández
    return "redirect:/profiles/monica-hernandez";
  }
  
  @GetMapping("/profiles/{id}") 
  public String detail(@PathVariable String id, Model model) {
    Profile p = service.getById(id);
    model.addAttribute("p", p);
    return "profile-detail";
  }
}
