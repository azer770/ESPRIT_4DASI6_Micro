package com.example.catalogueavis.Entities;

public enum Note {
    UN(1), DEUX(2), TROIS(3), QUATRE(4), CINQ(5);

    private final int valeur;

    Note(int valeur) {
        this.valeur = valeur;
    }

    public int getValeur() {
        return valeur;
    }
}
