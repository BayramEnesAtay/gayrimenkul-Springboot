package com.gazi.springboot.ilk.gayrimenkul.controller;

import com.gazi.springboot.ilk.gayrimenkul.GayrimenkulApplication;
import com.gazi.springboot.ilk.gayrimenkul.entity.Ilan;
import com.gazi.springboot.ilk.gayrimenkul.entity.Kullanici;
import com.gazi.springboot.ilk.gayrimenkul.entity.Yorum;
import com.gazi.springboot.ilk.gayrimenkul.service.IIlanService;
import com.gazi.springboot.ilk.gayrimenkul.service.IYorumService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/ilan")
public class IlanController {

    private final IIlanService ilanService;
    private final IYorumService yorumService;

    // Dependency Injection
    public IlanController(IIlanService ilanService, IYorumService yorumService) {
        this.ilanService = ilanService;
        this.yorumService = yorumService;
    }

    // 1. İlanları Listeleme ve Arama (Read)
    @GetMapping
    public String index(@RequestParam(value = "ara", required = false) String ara, Model model) {
        List<Ilan> ilanlar;
        if (ara != null && !ara.isEmpty()) {
            ilanlar = ilanService.ilanAra(ara);
        } else {
            ilanlar = ilanService.tumIlanlariGetir();
        }

        // Thymeleaf'e veriyi gönderiyoruz
        model.addAttribute("ilanlar", ilanlar);
        return "ilan/index";
    }

    // 2. İlan Ekleme Formunu Gösterme (Create - GET)
    @GetMapping("/ekle")
    public String ekleForm(Model model, HttpSession session, RedirectAttributes redirectAttributes) {
        // Güvenlik: Sadece giriş yapmış kullanıcılar ilan ekleyebilir
        if (session.getAttribute("kullanici") == null) {
            redirectAttributes.addFlashAttribute("hata", "İlan eklemek için giriş yapmalısınız.");
            return "redirect:/auth/login";
        }

        model.addAttribute("ilan", new Ilan());
        return "ilan/ekle";
    }

    // 3. İlan Ekleme İşlemini Kaydetme (Create - POST)
    @PostMapping("/ekle")
    public String ekleKaydet(@ModelAttribute Ilan ilan,
                             @RequestParam("resimDosyasi") MultipartFile resimDosyasi,
                             HttpSession session,
                             RedirectAttributes redirectAttributes) {

        Kullanici mevcutKullanici = (Kullanici) session.getAttribute("kullanici");
        if (mevcutKullanici == null) {
            return "redirect:/auth/login";
        }

        try {
            ilanService.ilanEkle(ilan, resimDosyasi, mevcutKullanici);
            redirectAttributes.addFlashAttribute("mesaj", "İlan başarıyla eklendi!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("hata", e.getMessage());
        }

        return "redirect:/ilan";
    }

    // 4. İlan Detay Sayfası
    @GetMapping("/detay/{id}")
    public String detay(@PathVariable("id") long id, Model model) {
        Ilan ilan = ilanService.ilanGetir(id);
        List<Yorum> yorumList = yorumService.ilanaAitYorumlariGetir(id);

        model.addAttribute("ilan", ilan);
        model.addAttribute("yorumlar",yorumList);
        model.addAttribute("yeniYorum", new Yorum());

        return "ilan/detay";
    }

    // 5.İlan Silme
    @PostMapping("/sil/{id}")
    public String sil(@PathVariable("id") long id,
                      HttpSession session,
                      RedirectAttributes redirectAttributes) {

        Kullanici mevcutKullanici = (Kullanici) session.getAttribute("kullanici");
        if (mevcutKullanici == null) {
            redirectAttributes.addFlashAttribute("hata", "İşlem yapmak için giriş yapmalısınız.");
            return "redirect:/auth/login";
        }

        try {
            ilanService.ilanSil(id, mevcutKullanici.getId());
            redirectAttributes.addFlashAttribute("mesaj", "İlan başarıyla silindi.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("hata", "BU işlem için yetkiniz bulunmamaktadır!");
        }

        return "redirect:/ilan";
    }

    // 6. İlan Güncelleme (GET)
    @GetMapping("/guncelle/{id}")
    public String guncelleForm(@PathVariable("id") long id,
                               Model model,
                               HttpSession session,
                               RedirectAttributes redirectAttributes) {

        Kullanici mevcutKullanici = (Kullanici) session.getAttribute("kullanici");
        if (mevcutKullanici == null) {
            return "redirect:/auth/login";
        }

        Ilan ilan = ilanService.ilanGetir(id);

        if (ilan != null) {

            if (!ilan.getKullanici().getId().equals(mevcutKullanici.getId())) {
                redirectAttributes.addFlashAttribute("hata", "Bu ilanı güncelleme yetkiniz yok.");
                return "redirect:/ilan/detay/" + id;
            }

            model.addAttribute("ilan", ilan);
            return "ilan/guncelle";

        } else {
            redirectAttributes.addFlashAttribute("hata", "Güncellenecek ilan bulunamadı.");
            return "redirect:/ilan";
        }
    }


    // 7. İlan güncelleme (POST)
    @PostMapping("/guncelle/{id}")
    public String guncelleKaydet(@PathVariable("id") long id,
                           @ModelAttribute("ilan") Ilan ilan, // Formdan gelen güncel veriler
                           @RequestParam(value = "yeniResim", required = false) MultipartFile yeniResim, // Opsiyonel yeni resim
                           HttpSession session,
                           RedirectAttributes redirectAttributes) {

        Kullanici mevcutKullanici = (Kullanici) session.getAttribute("kullanici");

        if (mevcutKullanici == null) {
            redirectAttributes.addFlashAttribute("hata", "İşlem yapmak için giriş yapmalısınız.");
            return "redirect:/auth/login";
        }


        try {
            ilanService.ilanGuncelle(id, ilan, yeniResim, mevcutKullanici.getId());

            redirectAttributes.addFlashAttribute("mesaj", "İlan başarıyla güncellendi.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("hata", "Güncelleme yapılırken hata oluştu!");
            return "redirect:/ilan/detay/" + id;
        }

        return "redirect:/ilan";
    }

}
