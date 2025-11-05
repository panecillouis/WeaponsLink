package com.weaponslink.web;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import com.weaponslink.model.Profile;
import com.weaponslink.service.ProfilesService;
import java.util.List;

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
  
  @GetMapping("/search")
  public String search(@RequestParam(required = false) String q) {
    if (q == null || q.isBlank()) {
      return "redirect:/";
    }
    
    List<Profile> results = service.search(q.trim());
    
    // Si encontramos exactamente un perfil, redirigir a él
    if (results.size() == 1) {
      return "redirect:/profiles/" + results.get(0).getId();
    }
    
    // Buscar por nombre exacto (case-insensitive)
    String searchName = q.trim().toLowerCase();
    for (Profile p : results) {
      if (p.getName().toLowerCase().equals(searchName)) {
        return "redirect:/profiles/" + p.getId();
      }
    }
    
    // Si hay múltiples resultados o ninguno, volver a la home
    // (Podrías crear una página de resultados aquí si quieres)
    return "redirect:/";
  }
  
  @GetMapping("/profiles/{id}") 
  public String detail(@PathVariable String id, Model model) {
    Profile p = service.getById(id);
    model.addAttribute("p", p);
    return "profile-detail";
  }
}
