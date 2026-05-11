package com.gazi.springboot.ilk.gayrimenkul.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "ilanlar")
public class Ilan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Başlık boş olamaz")
    @Size(min = 5, max = 100, message = "5-100 karakter olmalı")
    @Column(nullable = false)
    private String baslik;

    @NotBlank(message = "Açıklama boş olamaz")
    @Column(columnDefinition = "TEXT")
    private String aciklama;

    @NotNull(message = "Fiyat boş olamaz")
    @Positive(message = "Fiyat pozitif olmalı")
    private Double fiyat;

    @NotBlank(message = "Konum boş olamaz")
    private String konum;

    // Resim BLOB olarak saklanır
    // @Lob → MySQL'de LONGBLOB kolonuna karşılık gelir
    @Lob
    @Column(columnDefinition = "LONGBLOB")
    private byte[] resim;

    // İlan oluşturulma tarihi, otomatik set edilir
    private LocalDateTime olusturmaTarihi;

    // Bir ilanın birden fazla yorumu olabilir
    // cascade = yorumu ayrıca kaydetmene gerek yok, ilan kaydedilince otomatik kaydolur
    // orphanRemoval = ilandan koparılan yorum DB'den silinir
    @OneToMany(mappedBy = "ilan", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Yorum> yorumlar = new ArrayList<>();

    // Hangi kullanıcı ekledi
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "kullanici_id")
    private Kullanici kullanici;

    @PrePersist
    public void prePersist() {
        this.olusturmaTarihi = LocalDateTime.now();// bu sayede yenı ılan eklendıgınde zaman otomatık verılmıs olucak.
    }

    // Getters & Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getBaslik() { return baslik; }
    public void setBaslik(String baslik) { this.baslik = baslik; }

    public String getAciklama() { return aciklama; }
    public void setAciklama(String aciklama) { this.aciklama = aciklama; }

    public Double getFiyat() { return fiyat; }
    public void setFiyat(Double fiyat) { this.fiyat = fiyat; }

    public String getKonum() { return konum; }
    public void setKonum(String konum) { this.konum = konum; }

    public byte[] getResim() { return resim; }
    public void setResim(byte[] resim) { this.resim = resim; }

    public LocalDateTime getOlusturmaTarihi() { return olusturmaTarihi; }
    public void setOlusturmaTarihi(LocalDateTime olusturmaTarihi) { this.olusturmaTarihi = olusturmaTarihi; }

    public List<Yorum> getYorumlar() { return yorumlar; }
    public void setYorumlar(List<Yorum> yorumlar) { this.yorumlar = yorumlar; }

    public Kullanici getKullanici() { return kullanici; }
    public void setKullanici(Kullanici kullanici) { this.kullanici = kullanici; }

    public String getResimBase64() {
        if (resim != null) {
            return java.util.Base64.getEncoder().encodeToString(resim);
        }
        return null;
    }
}