package com.example.slide;

/** Estado de deslizamiento que se agrega a cada jugador. */
public interface Slider {
    int DURACION = 16;   // ticks (20 = 1 segundo)
    int ESPERA = 20;     // ticks entre deslizamientos

    int slide$ticks();
    boolean slide$canStart();
    void slide$start();
    void slide$stop();
    /** 0 = de pie, 1 = completamente deslizando (suavizado). */
    float slide$amount(float partialTick);
}
