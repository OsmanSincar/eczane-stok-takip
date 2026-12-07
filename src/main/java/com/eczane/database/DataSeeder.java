package com.eczane.database;

import com.eczane.model.Ilac;
import com.eczane.model.Tedarikci;
import com.eczane.service.IlacService;
import com.eczane.service.SatisService;
import com.eczane.service.TedarikciService;

import java.time.LocalDate;
import java.util.logging.Logger;

/**
 * Veritabanı boş olduğunda demo ve portfolyo sunumu için gerçekçi başlangıç verileri yükler.
 */
public final class DataSeeder {

    private static final Logger LOGGER = Logger.getLogger(DataSeeder.class.getName());

    private DataSeeder() {
    }

    public static void seedIfEmpty(TedarikciService tedarikciService,
                                   IlacService ilacService,
                                   SatisService satisService) {
        if (!tedarikciService.getAll().isEmpty()) {
            return;
        }

        LOGGER.info("Boş veritabanı tespit edildi; örnek eczane verileri yükleniyor...");

        Tedarikci mega = tedarikciService.ekle(new Tedarikci(
                null,
                "Örnek Marmara Ecza Deposu",
                "000 000 00 01",
                "Örnek Depo 1 / İstanbul",
                "marmara@example.com",
                ""
        ));

        Tedarikci anadolu = tedarikciService.ekle(new Tedarikci(
                null,
                "Örnek Anadolu Ecza Deposu",
                "000 000 00 02",
                "Örnek Depo 2 / Ankara",
                "anadolu@example.com",
                ""
        ));

        Tedarikci ege = tedarikciService.ekle(new Tedarikci(
                null,
                "Örnek Ege Ecza Deposu",
                "000 000 00 03",
                "Örnek Depo 3 / İzmir",
                "ege@example.com",
                ""
        ));

        LocalDate today = LocalDate.now();

        Ilac parol = ilacService.ilacEkle(new Ilac(
                null, "Parol 500 mg Tablet", "8699514010012", "Parasetamol",
                mega.getId(), 24.50, 42.00, today.plusMonths(14)
        ), 85, 15);

        Ilac majezik = ilacService.ilacEkle(new Ilac(
                null, "Majezik 100 mg Film Tablet", "8699508012345", "Flurbiprofen",
                anadolu.getId(), 52.00, 84.00, today.plusDays(45)
        ), 40, 10);

        Ilac augmentin = ilacService.ilacEkle(new Ilac(
                null, "Augmentin BID 1000 mg", "8699518011120", "Amoksisilin + Klavulanik Asit",
                ege.getId(), 135.00, 198.00, today.plusDays(25)
        ), 12, 10);

        Ilac dolorex = ilacService.ilacEkle(new Ilac(
                null, "Dolorex 50 mg Draje", "8699546093328", "Diklofenak Potasyum",
                anadolu.getId(), 44.00, 72.50, today.plusMonths(11)
        ), 8, 10);

        ilacService.ilacEkle(new Ilac(
                null, "Aspirin Protect 100 mg", "8699556010044", "Asetilsalisilik Asit",
                ege.getId(), 28.00, 49.00, today.plusMonths(18)
        ), 120, 20);

        Ilac arveles = ilacService.ilacEkle(new Ilac(
                null, "Arveles 25 mg Film Tablet", "8699586091023", "Deksketoprofen",
                mega.getId(), 48.00, 79.00, today.plusMonths(9)
        ), 4, 10);

        ilacService.ilacEkle(new Ilac(
                null, "Nurofen Cold & Flu", "8699636014518", "İbuprofen + Psödoefedrin",
                anadolu.getId(), 61.00, 96.00, today.plusMonths(7)
        ), 55, 10);

        ilacService.ilacEkle(new Ilac(
                null, "Apranax Fort 550 mg", "8699508098712", "Naproksen Sodyum",
                mega.getId(), 58.00, 92.00, today.plusMonths(16)
        ), 64, 12);

        satisService.satisYap(parol.getBarkod(), 5, parol.getSatisFiyati(), today.minusDays(10));
        satisService.satisYap(majezik.getBarkod(), 3, majezik.getSatisFiyati(), today.minusDays(6));
        satisService.satisYap(augmentin.getBarkod(), 4, augmentin.getSatisFiyati(), today.minusDays(3));
        satisService.satisYap(arveles.getBarkod(), 4, arveles.getSatisFiyati(), today.minusDays(1));
        satisService.satisYap(parol.getBarkod(), 6, parol.getSatisFiyati(), today);
    }
}
