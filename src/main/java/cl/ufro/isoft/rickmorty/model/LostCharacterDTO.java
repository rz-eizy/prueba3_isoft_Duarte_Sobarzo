package cl.ufro.isoft.rickmorty.model;

import com.fasterxml.jackson.annotation.JsonProperty;

public class LostCharacterDTO {

    private int id;
    private String nombre;
    private String genero;

    @JsonProperty("ubicacion_actual")
    private String ubicacionActual;

    private int episodios;

    public LostCharacterDTO(int id, String nombre, String genero, String ubicacionActual, int episodios) {
        this.id = id;
        this.nombre = nombre;
        this.genero = genero;
        this.ubicacionActual = ubicacionActual;
        this.episodios = episodios;
    }

    public int getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getGenero() {
        return genero;
    }

    public String getUbicacionActual() {
        return ubicacionActual;
    }

    public int getEpisodios() {
        return episodios;
    }
}
