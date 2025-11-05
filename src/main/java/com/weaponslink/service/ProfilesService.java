package com.weaponslink.service;

import com.weaponslink.model.Profile;
import java.util.*;

public interface ProfilesService {
    List<Profile> listAll();

    List<Profile> search(String q);

    Profile getById(String id);
}