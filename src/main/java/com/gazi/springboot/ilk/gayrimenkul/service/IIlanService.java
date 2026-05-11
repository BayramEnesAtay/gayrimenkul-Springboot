package com.gazi.springboot.ilk.gayrimenkul.service;

import com.gazi.springboot.ilk.gayrimenkul.entity.Ilan;
import com.gazi.springboot.ilk.gayrimenkul.entity.Kullanici;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Optional;

public interface IIlanService {
    void ilanEkle(Ilan ilan, MultipartFile resimDosyasi, Kullanici mevcutKullanici);
    List<Ilan> tumIlanlariGetir();
    List<Ilan> ilanAra(String ara);
    Ilan ilanGetir(long id);
    void ilanSil(long id,  long mevcutKullaniciId);
    public void ilanGuncelle(long ilanId, Ilan guncelIlan, MultipartFile yeniResim, long mevcutKullaniciId);
}
