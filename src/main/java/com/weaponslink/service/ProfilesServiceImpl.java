
package com.weaponslink.service;

import com.weaponslink.model.Profile;
import com.weaponslink.repo.ProfileRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import java.util.*;
import java.util.Locale;

@Service
@Transactional(readOnly = true)
public class ProfilesServiceImpl implements ProfilesService {
  private final ProfileRepository repo;

  public ProfilesServiceImpl(ProfileRepository repo) {
    this.repo = repo;
  }

  public List<Profile> listAll() {
    return repo.findAll();
  }

  public List<Profile> search(String q) {
    return (q == null || q.isBlank()) ? listAll() : repo.search(q.trim());
  }

  public Profile getById(String id) {
    String n = id == null ? null : id.trim().toLowerCase(Locale.ROOT);
    return repo.findWithAllById(n)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Perfil no encontrado: " + n));
  }
}
