package com.gazi.springboot.ilk.gayrimenkul.service;

import com.gazi.springboot.ilk.gayrimenkul.entity.Ilan;
import com.gazi.springboot.ilk.gayrimenkul.entity.Kullanici;
import com.gazi.springboot.ilk.gayrimenkul.repository.IlanRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

@Service
public class IlanService implements IIlanService {

    private final IlanRepository ilanRepository;

    public IlanService(IlanRepository ilanRepository){
        this.ilanRepository = ilanRepository;
    }

    @Override
    public List<Ilan> ilanAra(String ara) {
        return ilanRepository.aramaYap(ara);
    }

    @Override
    @Transactional
    public void ilanEkle(Ilan ilan, MultipartFile resimDosyasi, Kullanici mevcutKullanici) {
        try {
            ilan.setKullanici(mevcutKullanici);

            if (resimDosyasi != null && !resimDosyasi.isEmpty()) {
                byte[] resimBytes = resimDosyasi.getBytes();
                ilan.setResim(resimBytes);
            }

            ilanRepository.save(ilan);

        } catch (IOException e) {
            throw new RuntimeException("Resim yüklenirken bir hata oluştu: " + e.getMessage());
        }
    }

    @Override
    public List<Ilan> tumIlanlariGetir() {
        return ilanRepository.findAll();
    }

    @Override
    public Ilan ilanGetir(long id){
        return ilanRepository.findById(id).get();
    }
    @Override
    @Transactional
    public void ilanSil(long ilanId, long mevcutKullaniciId) {
        Optional<Ilan> ilanOpt = ilanRepository.findById(ilanId);

        if (ilanOpt.isPresent()) {
            Ilan ilan = ilanOpt.get();

            if (ilan.getKullanici().getId() == mevcutKullaniciId) {
                ilanRepository.deleteById(ilanId);
            } else {

                throw new RuntimeException("Bu ilanı silme yetkiniz yok!");
            }
        } else {
            throw new RuntimeException("Silinecek ilan bulunamadı.");
        }
    }

    @Override
    @Transactional
    public void ilanGuncelle(long ilanId, Ilan guncelIlan, MultipartFile yeniResim, long mevcutKullaniciId) {
        Optional<Ilan> mevcutIlanOpt = ilanRepository.findById(ilanId);

        if (mevcutIlanOpt.isPresent()) {
            Ilan mevcutIlan = mevcutIlanOpt.get();

            if (mevcutIlan.getKullanici().getId() != mevcutKullaniciId) {
                throw new RuntimeException("Bu ilanı güncelleme yetkiniz yok!");
            }

            mevcutIlan.setBaslik(guncelIlan.getBaslik());
            mevcutIlan.setAciklama(guncelIlan.getAciklama());
            mevcutIlan.setFiyat(guncelIlan.getFiyat());
            mevcutIlan.setKonum(guncelIlan.getKonum());

            // Resim yükleme kontrolu
            try {
                if (yeniResim != null && !yeniResim.isEmpty()) {
                    mevcutIlan.setResim(yeniResim.getBytes());
                }
            } catch (IOException e) {
                throw new RuntimeException("Yeni resim yüklenirken hata oluştu: " + e.getMessage());
            }

            ilanRepository.save(mevcutIlan);
        } else {
            throw new RuntimeException("Güncellenecek ilan bulunamadı.");
        }
    }

}
