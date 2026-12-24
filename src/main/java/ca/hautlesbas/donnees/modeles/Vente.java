package ca.hautlesbas.donnees.modeles;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import java.time.LocalDate;
import java.util.LinkedHashSet;
import java.util.Set;

@JsonPropertyOrder({"id", "date", "client", "total", "chaussettes"})
public class Vente {

    private int id;

    private LocalDate date;
    private String client;

    private Set<Chaussette> chaussettes = new LinkedHashSet<>();

    public Vente() {
    }

    public Vente(int id, LocalDate date, String client) {
        this.id = id;
        this.date = date;
        this.client = client;
    }

    public int getId() {
        return id;
    }
    public void setId(int id) {
        this.id = id;
    }

    public LocalDate getDate() {
        return date;
    }
    public void setDate(LocalDate date) {
        this.date = date;
    }

    public String getClient() {
        return client;
    }
    public void setClient(String client) {
        this.client = client;
    }

    public Set<Chaussette> getChaussettes() {
        return chaussettes;
    }

    public void setChaussettes(Set<Chaussette> chaussettes) {
        if (chaussettes == null) {
            this.chaussettes = new LinkedHashSet<>();
        } else {
            this.chaussettes = chaussettes;
        }
    }

    public double getTotal() {
        double total = chaussettes.stream().mapToDouble(Chaussette::getPrix).sum();
        return Math.round(total * 100.0) / 100.0;
    }
}