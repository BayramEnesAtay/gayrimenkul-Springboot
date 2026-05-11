package com.gazi.springboot.ilk.gayrimenkul.controller;

import com.gazi.springboot.ilk.gayrimenkul.entity.Kullanici;
import com.gazi.springboot.ilk.gayrimenkul.service.KullaniciService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Optional;

@Controller
@RequestMapping("/auth")
public class AuthController {
    private final KullaniciService kullaniciService;

    public AuthController(KullaniciService kullaniciService){
        this.kullaniciService = kullaniciService;
    }

    @GetMapping("/kayit")
    public String kayitForm(Model model) {
        // Create an empty user object to bind to the form
        model.addAttribute("kullanici", new Kullanici());
        return "auth/kayit";
    }

    @PostMapping("/kayit")
    public String kayitKaydet(@ModelAttribute Kullanici kullanici, RedirectAttributes redirectAttributes){
        try {
            // Service handles BCrypt hashing before saving
            kullaniciService.kaydet(kullanici);
            redirectAttributes.addFlashAttribute("mesaj", "Kayıt başarılı! Lütfen giriş yapın.");
            return "redirect:/auth/login";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("hata", "Kayıt olurken bir hata oluştu: " );
            return "redirect:/auth/kayit";
        }

    }

    @GetMapping("/login")
    public String loginForm() {
        return "auth/login";
    }

    @PostMapping("/login")
    public String loginIslemi(@RequestParam("kullaniciAdi") String kullaniciAdi,
                              @RequestParam("sifre") String sifre,
                              HttpSession session,
                              RedirectAttributes redirectAttributes) {
        try {
            Optional<Kullanici> kullaniciOpt = kullaniciService.dogrula(kullaniciAdi, sifre);

            if (kullaniciOpt.isPresent()) {
                session.setAttribute("kullanici", kullaniciOpt.get());
                return "redirect:/ilan";
            } else {
                redirectAttributes.addFlashAttribute("hata", "Kullanıcı adı veya şifre hatalı!");
                return "redirect:/auth/login";
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("hata", "Giriş başarısız: ");
            return "redirect:/auth/login";
        }
    }


    @GetMapping("/logout")
    public String logout(HttpSession session, RedirectAttributes redirectAttributes) {
        session.invalidate();
        redirectAttributes.addFlashAttribute("mesaj", "Başarıyla çıkış yaptınız.");
        return "redirect:/auth/login";
    }

}
