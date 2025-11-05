
package com.weaponslink.model;
import jakarta.persistence.*;import java.util.*;
@Entity @Table(name="profiles")
public class Profile {
  @Id private String id;
  private String name,title,department,location,email,handle;
  @Column(length=2000) private String summary;
  @ElementCollection(fetch=FetchType.LAZY) @CollectionTable(name="profile_skills", joinColumns=@JoinColumn(name="profile_id"))
  @Column(name="skill") private Set<String> skills=new HashSet<>();
  @ElementCollection(fetch=FetchType.LAZY) @CollectionTable(name="profile_links", joinColumns=@JoinColumn(name="profile_id"))
  @Column(name="link") private Set<String> links=new HashSet<>();
  @ElementCollection(fetch=FetchType.LAZY) @CollectionTable(name="profile_clues", joinColumns=@JoinColumn(name="profile_id"))
  @MapKeyColumn(name="k") @Column(name="v", length=1000) private Map<String,String> clues=new HashMap<>();
  @ManyToMany(fetch=FetchType.LAZY) @JoinTable(name="profile_connections", joinColumns=@JoinColumn(name="profile_id"), inverseJoinColumns=@JoinColumn(name="connection_id"))
  private Set<Profile> connections=new HashSet<>();
  // getters/setters
  public String getId(){return id;} public void setId(String id){this.id=id;}
  public String getName(){return name;} public void setName(String v){name=v;}
  public String getTitle(){return title;} public void setTitle(String v){title=v;}
  public String getDepartment(){return department;} public void setDepartment(String v){department=v;}
  public String getLocation(){return location;} public void setLocation(String v){location=v;}
  public String getEmail(){return email;} public void setEmail(String v){email=v;}
  public String getHandle(){return handle;} public void setHandle(String v){handle=v;}
  public String getSummary(){return summary;} public void setSummary(String v){summary=v;}
  public Set<String> getSkills(){return skills;} public void setSkills(Set<String> v){skills=v;}
  public Set<String> getLinks(){return links;} public void setLinks(Set<String> v){links=v;}
  public Map<String,String> getClues(){return clues;} public void setClues(Map<String,String> v){clues=v;}
  public Set<Profile> getConnections(){return connections;} public void setConnections(Set<Profile> v){connections=v;}
}
