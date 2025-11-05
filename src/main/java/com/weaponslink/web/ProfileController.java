
package com.weaponslink.web;
import com.weaponslink.model.Profile;import com.weaponslink.service.ProfilesService;
import org.springframework.stereotype.Controller;import org.springframework.ui.Model;import org.springframework.web.bind.annotation.*;import java.util.*;
@Controller public class ProfileController{
  private final ProfilesService service; public ProfileController(ProfilesService s){this.service=s;}
  @GetMapping("/") public String home(@RequestParam(value="q",required=false) String q, Model model){
    List<Profile> r = service.search(q); model.addAttribute("profiles", r); model.addAttribute("q", q); model.addAttribute("count", r.size()); return "profiles";}
  @GetMapping("/profiles/{id}") public String detail(@PathVariable String id, Model model){ Profile p = service.getById(id); model.addAttribute("p", p); return "profile-detail";}
}
