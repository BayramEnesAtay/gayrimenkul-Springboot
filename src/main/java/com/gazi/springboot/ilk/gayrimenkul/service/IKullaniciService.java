package com.gazi.springboot.ilk.gayrimenkul.service;

import com.gazi.springboot.ilk.gayrimenkul.entity.Kullanici;
import java.util.Optional;

public interface IKullaniciService {
    void kaydet(Kullanici kullanici);
    Optional<Kullanici> dogrula(String kullaniciAdi, String sifre);
    boolean kullaniciVarMi(String kullaniciAdi);
}