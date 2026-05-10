package com.gazi.springboot.ilk.gayrimenkul.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

@Entity
@Table(name = "yorumlar")
public class Yorum {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Yorum boş olamaz")
    @Size(min = 3, max = 500, message = "3-500 karakter olmalı")
    @Column(columnDefinition = "TEXT", nullable = false)
    private String icerik;

    private LocalDateTime tarih;

    // Yorum hangi ilana ait — ilanlar tablosunda yorum_id değil,
    // yorumlar tablosunda ilan_id tutulur (foreign key burada)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ilan_id", nullable = false)
    private Ilan ilan;

    // Yorumu hangi kullanıcı yazdı
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "kullanici_id", nullable = false)
    private Kullanici kullanici;

    @PrePersist
    public void prePersist() {
        this.tarih = LocalDateTime.now();
    }

    // Getters & Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getIcerik() { return icerik; }
    public void setIcerik(String icerik) { this.icerik = icerik; }

    public LocalDateTime getTarih() { return tarih; }
    public void setTarih(LocalDateTime tarih) { this.tarih = tarih; }

    public Ilan getIlan() { return ilan; }
    public void setIlan(Ilan ilan) { this.ilan = ilan; }

    public Kullanici getKullanici() { return kullanici; }
    public void setKullanici(Kullanici kullanici) { this.kullanici = kullanici; }
}