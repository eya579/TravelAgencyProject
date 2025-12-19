package com.travel.rest;

import jakarta.persistence.*;

@Entity
public class Hotel {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String nom;
    private String ville;
    private double prix;


    public Hotel() {}
    public Hotel(String nom, String ville, double prix) {
        this.nom = nom; this.ville = ville; this.prix = prix;
    }
    public Long getId() { return id; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public String getVille() { return ville; }
    public void setVille(String ville) { this.ville = ville; }
    public double getPrix() { return prix; }
    public void setPrix(double prix) { this.prix = prix; }

    @Override
    public String toString() { return nom + " (" + ville + ") - " + prix + "€"; }
}