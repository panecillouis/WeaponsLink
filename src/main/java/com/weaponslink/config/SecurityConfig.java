
package com.weaponslink.config;
import org.springframework.context.annotation.*;import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.*;import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;import org.springframework.security.web.header.writers.XXssProtectionHeaderWriter;
@Configuration public class SecurityConfig{
  @Bean SecurityFilterChain filterChain(HttpSecurity http) throws Exception{
    http.authorizeHttpRequests(a->a.requestMatchers("/css/**","/images/**").permitAll()
      .requestMatchers("/","/profiles/**").hasAnyRole("USER","ADMIN").anyRequest().authenticated())
      .headers(h->h.contentSecurityPolicy(csp->csp.policyDirectives("default-src 'self'; img-src 'self' data:; style-src 'self'; script-src 'self'; object-src 'none'; frame-ancestors 'self'"))
        .xssProtection(x->x.headerValue(XXssProtectionHeaderWriter.HeaderValue.ENABLED_MODE_BLOCK))
        .httpStrictTransportSecurity(hsts->hsts.includeSubDomains(true).preload(true))
        .frameOptions(f->f.sameOrigin())
        .referrerPolicy(r->r.policy(org.springframework.security.web.header.writers.ReferrerPolicyHeaderWriter.ReferrerPolicy.NO_REFERRER)))
      .csrf(Customizer.withDefaults()).formLogin(l->l.permitAll()).logout(Customizer.withDefaults())
      .sessionManagement(s->s.sessionFixation().migrateSession());
    return http.build();
  }
  @Bean UserDetailsService users(PasswordEncoder enc){
    return new InMemoryUserDetailsManager(
      User.withUsername("admin").password(enc.encode("S3cure-Admin!")).roles("ADMIN","USER").build(),
      User.withUsername("user").password(enc.encode("S3cure-User!")).roles("USER").build());
  }
  @Bean PasswordEncoder passwordEncoder(){return new BCryptPasswordEncoder();}
}
