package com.esitec.undergroundpad.model;

public abstract class Utilisateur {
    protected int id;
    protected String nom;
    protected String prenom;
    protected String email;
    protected String motDePasse;
    protected String googleId;
    protected String photoUrl;
    protected String photoPath; // chemin local vers la photo
    protected Role role;
    protected boolean valide;

    public Utilisateur() {}

    public Utilisateur(int id, String nom, String prenom,
            String email, Role role, boolean valide) {
        this.id = id; this.nom = nom; this.prenom = prenom;
        this.email = email; this.role = role; this.valide = valide;
    }

    public abstract String getDashboardTitle();

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public String getPrenom() { return prenom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getMotDePasse() { return motDePasse; }
    public void setMotDePasse(String motDePasse) { this.motDePasse = motDePasse; }
    public String getGoogleId() { return googleId; }
    public void setGoogleId(String googleId) { this.googleId = googleId; }
    public String getPhotoUrl() { return photoUrl; }
    public void setPhotoUrl(String photoUrl) { this.photoUrl = photoUrl; }
    public String getPhotoPath() { return photoPath; }
    public void setPhotoPath(String photoPath) { this.photoPath = photoPath; }
    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }
    public boolean isValide() { return valide; }
    public void setValide(boolean valide) { this.valide = valide; }
    public String getNomComplet() { return prenom + " " + nom; }
}
