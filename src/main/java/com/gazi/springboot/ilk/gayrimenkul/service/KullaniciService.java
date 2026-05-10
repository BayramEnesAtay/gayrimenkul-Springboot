package com.gazi.springboot.ilk.gayrimenkul.service;

import com.gazi.springboot.ilk.gayrimenkul.entity.Kullanici;
import com.gazi.springboot.ilk.gayrimenkul.repository.KullaniciRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import java.util.Optional;

@Service
public class KullaniciService implements IKullaniciService {

    private final KullaniciRepository kullaniciRepository;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public KullaniciService(KullaniciRepository kullaniciRepository) {
        this.kullaniciRepository = kullaniciRepository;
    }

    @Override
    public void kaydet(Kullanici kullanici) {
        kullanici.setSifreHash(encoder.encode(kullanici.getSifreHash()));
        kullaniciRepository.save(kullanici);
    }

    @Override
    public Optional<Kullanici> dogrula(String kullaniciAdi, String sifre) {
        Optional<Kullanici> kullanici = kullaniciRepository.findByKullaniciAdi(kullaniciAdi);
        if (kullanici.isPresent() && encoder.matches(sifre, kullanici.get().getSifreHash())) {
            return kullanici;
        }
        return Optional.empty();
    }

    @Override
    public boolean kullaniciVarMi(String kullaniciAdi) {
        return kullaniciRepository.findByKullaniciAdi(kullaniciAdi).isPresent();
    }
}