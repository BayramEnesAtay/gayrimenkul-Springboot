package com.gazi.springboot.ilk.gayrimenkul.controller;

import com.gazi.springboot.ilk.gayrimenkul.entity.Kullanici;
import com.gazi.springboot.ilk.gayrimenkul.entity.Yorum;
import com.gazi.springboot.ilk.gayrimenkul.service.IYorumService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/yorum")
public class YorumController {

    private final IYorumService yorumService;

    public YorumController(IYorumService yorumService) {
        this.yorumService = yorumService;
    }

    // Yorum Ekleme İşlemi (POST)
    @PostMapping("/ekle")
    public String yorumEkle(@RequestParam("ilanId") Long ilanId,
                            @ModelAttribute Yorum yeniYorum,
                            HttpSession session,
                            RedirectAttributes redirectAttributes) {

        Kullanici mevcutKullanici = (Kullanici) session.getAttribute("kullanici");
        if (mevcutKullanici == null) {
            redirectAttributes.addFlashAttribute("hata", "Yorum yapmak için giriş yapmalısınız.");
            return "redirect:/auth/login";
        }

        try {
            yorumService.yorumEkle(ilanId, mevcutKullanici.getId(), yeniYorum);
            redirectAttributes.addFlashAttribute("mesaj", "Yorumunuz eklendi!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("hata", "Bir hata oluştu!");
        }

        return "redirect:/ilan/detay/" + ilanId;
    }

    // Yorum Silme İşlemi (POST)
    @PostMapping("/sil/{id}")
    public String yorumSil(@PathVariable("id") Long yorumId,
                           @RequestParam("ilanId") Long ilanId,
                           HttpSession session,
                           RedirectAttributes redirectAttributes) {

        Kullanici mevcutKullanici = (Kullanici) session.getAttribute("kullanici");
        if (mevcutKullanici == null) {
            return "redirect:/auth/login";
        }

        try {
            yorumService.yorumSil(yorumId, mevcutKullanici.getId());
            redirectAttributes.addFlashAttribute("mesaj", "Yorum silindi.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("hata", "Silme işlemi yapılırken bir hata oluştu!");
        }

        return "redirect:/ilan/detay/" + ilanId;
    }
}