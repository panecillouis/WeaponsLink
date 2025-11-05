package com.weaponslink.importer;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.weaponslink.model.Profile;
import com.weaponslink.repo.ProfileRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

/**
 * Importa/actualiza perfiles desde JSON y enlaza conexiones.
 * - Upsert: si el perfil existe, se actualiza.
 * - Siempre reconstituye conexiones (útil si la BD quedó a medias).
 * - Ejecuta todo en @Transactional para evitar LazyInitialization.
 */
@Component
public class DataImporter implements CommandLineRunner {

    private final ProfileRepository repo;
    private final ObjectMapper mapper = new ObjectMapper();

    public DataImporter(ProfileRepository repo) {
        this.repo = repo;
    }

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        // 1) Cargar JSON (por PROFILES_JSON o por classpath)
        InputStream in = resolveInputStream();
        List<ProfileJson> items = mapper.readValue(in, new TypeReference<List<ProfileJson>>() {});

        // 2) Map temporal para acceder por id normalizado
        Map<String, Profile> byId = new HashMap<>();

        // 3) Upsert de perfiles base (sin conexiones)
        for (ProfileJson pj : items) {
            String id = norm(pj.id);
            Profile p = repo.findById(id).orElseGet(Profile::new);
            p.setId(id);
            p.setName(safe(pj.name));
            p.setTitle(safe(pj.title));
            p.setDepartment(safe(pj.department));
            p.setLocation(safe(pj.location));
            p.setEmail(safe(pj.email));
            p.setHandle(safe(pj.handle));
            p.setSummary(safe(pj.summary));

            // colecciones: limpiamos y volvemos a cargar
            p.getSkills().clear();
            if (pj.skills != null) p.getSkills().addAll(pj.skills);

            p.getLinks().clear();
            if (pj.links != null) p.getLinks().addAll(pj.links);

            p.getClues().clear();
            if (pj.clues != null) p.getClues().putAll(pj.clues);

            // OJO: no tocamos connections en este primer pase
            repo.save(p);
            byId.put(id, p);
        }

        // 4) Enlazar conexiones SIEMPRE (backfill si faltaban)
        for (ProfileJson pj : items) {
            if (pj.connections == null || pj.connections.isEmpty()) continue;

            Profile p = byId.get(norm(pj.id));
            if (p == null) continue;

            // Trabajamos sobre el Set dentro de la TX
            for (String cidRaw : pj.connections) {
                String cid = norm(cidRaw);
                Profile c = byId.get(cid);
                if (c != null && !cid.equals(p.getId())) {
                    p.getConnections().add(c);
                    // (opcional pero recomendable) bidireccional:
                    c.getConnections().add(p);
                }
            }
            repo.save(p);
        }

        System.out.println("Importación completa. Perfiles: " + repo.count());
    }

    // ---------------- utilidades ----------------

    private InputStream resolveInputStream() throws Exception {
        String pathEnv = System.getenv("PROFILES_JSON");
        if (pathEnv != null && !pathEnv.isBlank() && Files.exists(Path.of(pathEnv))) {
            return Files.newInputStream(Path.of(pathEnv));
        }
        // default: classpath
        return new ClassPathResource("data/profiles.json").getInputStream();
    }

    private String norm(String s) {
        return s == null ? null : s.trim().toLowerCase(Locale.ROOT);
    }

    private String safe(String s) {
        return s == null ? "" : s.trim();
    }
}
