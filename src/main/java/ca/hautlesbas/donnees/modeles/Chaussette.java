package ca.hautlesbas.donnees.modeles;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import java.util.Objects;

@JsonPropertyOrder({"id", "taille", "couleur", "tissu", "prix"})
public class Chaussette {

    private int id;


    private String taille;
    private String couleur;
    private String tissu;

    private double prix;

    public Chaussette() {
    }

    public Chaussette(int id, String taille, String couleur, String tissu, double prix) {
        this.id = id;
        this.taille = taille;
        this.couleur = couleur;
        this.tissu = tissu;
        this.prix = prix;
    }

    public int getId() {

        return id;
    }
    public void setId(int id) {

        this.id = id;
    }

    public String getTaille() {

        return taille;
    }
    public void setTaille(String taille) {

        this.taille = taille;
    }

    public String getCouleur() {

        return couleur;
    }
    public void setCouleur(String couleur) {

        this.couleur = couleur;
    }

    public String getTissu() {

        return tissu;
    }
    public void setTissu(String tissu) {

        this.tissu = tissu;
    }

    public double getPrix() {

        return prix;
    }
    public void setPrix(double prix) {

        this.prix = prix;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Chaussette autre)) {
            return false;
        }
        return id == autre.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
