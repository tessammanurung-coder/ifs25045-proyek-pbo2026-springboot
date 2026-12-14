package org.delcom.ifs25045proyekpbo2026springboot.framework.view;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.Html;
import com.vaadin.flow.component.html.Div;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Ilustrasi SVG inline bertema Cozy Cottagecore (tanpa URL eksternal).
 */
final class CozyArt {

    private static final List<String> TIPS = List.of(
            "Jangan lupa cek air minum hewan peliharaanmu hari ini!",
            "Sikat bulu kucing tiap hari mengurangi bulu rontok.",
            "Jadwalkan vaksin ulang sebelum tanggalnya lewat.",
            "Ajak anjing jalan santai 20 menit pagi ini.",
            "Bersihkan mangkuk makan setelah dipakai.",
            "Timbang berat badan hewan sebulan sekali.",
            "Potong kuku hewan dengan lembut dan sabar."
    );

    private CozyArt() {
    }

    static String randomTip() {
        return TIPS.get(ThreadLocalRandom.current().nextInt(TIPS.size()));
    }

    static Html svg(String markup) {
        return new Html(markup);
    }

    private static final String PAW_PATH =
            "<ellipse cx='12' cy='16.5' rx='5.8' ry='4.6'/>"
            + "<ellipse cx='5.7' cy='11.2' rx='2.25' ry='3.25' transform='rotate(-24 5.7 11.2)'/>"
            + "<ellipse cx='9.3' cy='6.7' rx='2.25' ry='3.45' transform='rotate(-8 9.3 6.7)'/>"
            + "<ellipse cx='14.7' cy='6.7' rx='2.25' ry='3.45' transform='rotate(8 14.7 6.7)'/>"
            + "<ellipse cx='18.3' cy='11.2' rx='2.25' ry='3.25' transform='rotate(24 18.3 11.2)'/>";

    private static final String LEAF_PATH =
            "<path d='M4 20C4 10 10 4 20 4c0 10-6 16-16 16z'/><path d='M4 20L14 10' stroke='#FAF7EE' "
            + "stroke-width='1.4' fill='none' stroke-linecap='round'/>";

    static String pawMarkup(int size, String color) {
        return "<svg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 24 24' width='" + size + "' height='" + size
                + "' fill='" + color + "' aria-hidden='true'>" + PAW_PATH + "</svg>";
    }

    static Html paw(int size, String color) {
        return svg(pawMarkup(size, color));
    }

    static Html leaf(int size, String color) {
        return svg("<svg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 24 24' width='" + size + "' height='" + size
                + "' fill='" + color + "' aria-hidden='true'>" + LEAF_PATH + "</svg>");
    }

    /** Ikon kecil untuk kartu statistik: "paw", "leaf", atau "bowl". */
    static Html statIcon(String kind, String color) {
        String body = switch (kind) {
            case "leaf" -> LEAF_PATH.replace("fill='none'", "fill='none'");
            case "bowl" -> "<path d='M3 12h18c0 5-4 8-9 8s-9-3-9-8z'/><circle cx='8' cy='8' r='2'/><circle cx='12.5' cy='6.5' r='2'/>"
                    + "<circle cx='16.5' cy='8.5' r='1.8'/>";
            default -> PAW_PATH;
        };
        return svg("<svg class='pc-stat-icon' xmlns='http://www.w3.org/2000/svg' viewBox='0 0 24 24' width='34' height='34' fill='"
                + color + "' aria-hidden='true'>" + body + "</svg>");
    }

    /** Kucing flat storybook. */
    static String catMarkup(int size) {
        return "<svg class='pc-mascot' xmlns='http://www.w3.org/2000/svg' viewBox='0 0 100 100' preserveAspectRatio='xMidYMid meet' width='" + size
                + "' height='" + size + "' aria-hidden='true'>"
                + "<path d='M22 40 L26 12 L46 30 Z' fill='#E8A55E' stroke='#8A5A2B' stroke-width='2.5' stroke-linejoin='round'/>"
                + "<path d='M78 40 L74 12 L54 30 Z' fill='#E8A55E' stroke='#8A5A2B' stroke-width='2.5' stroke-linejoin='round'/>"
                + "<path d='M27 22 L31 32 L39 29 Z M73 22 L69 32 L61 29 Z' fill='#F4C6A0'/>"
                + "<ellipse cx='50' cy='58' rx='32' ry='28' fill='#F0B26E' stroke='#8A5A2B' stroke-width='2.5'/>"
                + "<path d='M42 33 q8 -5 16 0 M30 46 q4 -2 8 0 M62 46 q4 -2 8 0' stroke='#C98544' stroke-width='3' fill='none' stroke-linecap='round'/>"
                + "<ellipse cx='50' cy='68' rx='13' ry='10' fill='#FBE7CC'/>"
                + "<ellipse cx='38' cy='56' rx='4' ry='5' fill='#3D3522'/><ellipse cx='62' cy='56' rx='4' ry='5' fill='#3D3522'/>"
                + "<circle cx='39.5' cy='54' r='1.4' fill='#fff'/><circle cx='63.5' cy='54' r='1.4' fill='#fff'/>"
                + "<path d='M46 64 h8 l-4 4 z' fill='#D9777A'/>"
                + "<path d='M50 68 v3 M50 71 q-4 4 -8 1 M50 71 q4 4 8 1' stroke='#8A5A2B' stroke-width='2' fill='none' stroke-linecap='round'/>"
                + "<ellipse cx='29' cy='66' rx='5' ry='3.2' fill='#F2A58F' opacity='.55'/><ellipse cx='71' cy='66' rx='5' ry='3.2' fill='#F2A58F' opacity='.55'/>"
                + "</svg>";
    }

    static Html cat(int size) {
        return svg(catMarkup(size));
    }

    /** Anjing kecil flat storybook, dipakai pada widget tips. */
    static Html dog(int size) {
        return svg("<svg class='pc-mascot pc-tip-dog' xmlns='http://www.w3.org/2000/svg' viewBox='0 0 100 100' preserveAspectRatio='xMidYMid meet' width='" + size
                + "' height='" + size + "' aria-hidden='true'>"
                + "<ellipse cx='50' cy='91' rx='28' ry='4' fill='#203A2A' opacity='.25'/>"
                + "<g class='pc-dog-ear-left'><path d='M27 33C16 26 10 34 12 48c1 11 6 19 13 17c7-2 9-15 8-24z' fill='#9A704A' stroke='#5E4228' stroke-width='2.4' stroke-linejoin='round'/>"
                + "<path d='M25 39c-5-3-7 2-6 8c1 5 3 8 6 7' fill='none' stroke='#D49A7B' stroke-width='3' stroke-linecap='round'/></g>"
                + "<g class='pc-dog-ear-right'><path d='M73 33c11-7 17 1 15 15c-1 11-6 19-13 17c-7-2-9-15-8-24z' fill='#9A704A' stroke='#5E4228' stroke-width='2.4' stroke-linejoin='round'/>"
                + "<path d='M75 39c5-3 7 2 6 8c-1 5-3 8-6 7' fill='none' stroke='#D49A7B' stroke-width='3' stroke-linecap='round'/></g>"
                + "<g class='pc-dog-head'>"
                + "<path d='M50 20c-18 0-30 13-30 31v10c0 15 13 25 30 25s30-10 30-25V51c0-18-12-31-30-31z' fill='#E6C79A' stroke='#5E4228' stroke-width='2.6'/>"
                + "<path d='M31 33c7-9 17-13 25-11c8 2 13 7 16 13c-7-4-12-6-20-5c-8 0-13 2-21 6z' fill='#C9A271'/>"
                + "<path d='M33 47q5-4 10 0m14 0q5-4 10 0' fill='none' stroke='#5E4228' stroke-width='2' stroke-linecap='round'/>"
                + "<ellipse cx='39' cy='52' rx='4' ry='5' fill='#3D3522'/><ellipse cx='61' cy='52' rx='4' ry='5' fill='#3D3522'/>"
                + "<circle cx='40.3' cy='50.3' r='1.5' fill='#FFFDF5'/><circle cx='62.3' cy='50.3' r='1.5' fill='#FFFDF5'/>"
                + "<ellipse cx='31' cy='61' rx='5.3' ry='3.2' fill='#E89B84' opacity='.82'/><ellipse cx='69' cy='61' rx='5.3' ry='3.2' fill='#E89B84' opacity='.82'/>"
                + "<ellipse cx='50' cy='64' rx='15' ry='11' fill='#FBEBD2'/>"
                + "<path d='M45 59q5-5 10 0q-1 5-5 5q-4 0-5-5z' fill='#3D3522'/>"
                + "<path d='M50 64v4m0 0q-5 5-9 1m9-1q5 5 9 1' stroke='#5E4228' stroke-width='2' fill='none' stroke-linecap='round'/>"
                + "</g>"
                + "<path d='M28 75q22 15 44 0' fill='none' stroke='#C8704A' stroke-width='7' stroke-linecap='round'/>"
                + "<path d='M50 77l5 5-5 7-5-7z' fill='#F0C965' stroke='#A57A27' stroke-width='1.5' stroke-linejoin='round'/>"
                + "<g transform='translate(45.5 79)' fill='#8A6423'>"
                + "<ellipse cx='4.5' cy='6.3' rx='2.6' ry='2'/><ellipse cx='1.5' cy='3.5' rx='1' ry='1.5'/>"
                + "<ellipse cx='3.5' cy='1.5' rx='1' ry='1.5'/><ellipse cx='5.5' cy='1.5' rx='1' ry='1.5'/>"
                + "<ellipse cx='7.5' cy='3.5' rx='1' ry='1.5'/></g>"
                + "</svg>");
    }

    /** Ikon lonceng pengingat. */
    static Html bell(int size, String color) {
        return svg("<svg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 24 24' width='" + size + "' height='" + size
                + "' fill='" + color + "' aria-hidden='true'>"
                + "<path d='M12 3a6 6 0 0 0-6 6v3.2c0 .7-.3 1.4-.8 1.9L3.8 15.5c-.6.6-.2 1.5.7 1.5h15c.9 0 1.3-.9.7-1.5l-1.4-1.4c-.5-.5-.8-1.2-.8-1.9V9a6 6 0 0 0-6-6z'/>"
                + "<path d='M9.5 19a2.5 2.5 0 0 0 5 0z'/></svg>");
    }

    /** Hewan tertidur untuk empty state. */
    static Html sleepingPet() {
        return svg("<svg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 200 120' preserveAspectRatio='xMidYMid meet' width='200' height='120' aria-hidden='true'>"
                + "<ellipse cx='100' cy='104' rx='78' ry='9' fill='#E4DCC6'/>"
                + "<ellipse cx='100' cy='86' rx='70' ry='24' fill='#C8704A' stroke='#9A4F2E' stroke-width='2.5'/>"
                + "<ellipse cx='100' cy='80' rx='56' ry='15' fill='#E7A27C'/>"
                + "<path d='M52 78 q-8 -34 22 -40 q36 -8 62 6 q26 12 12 36 z' fill='#F0B26E' stroke='#8A5A2B' stroke-width='2.5' stroke-linejoin='round'/>"
                + "<path d='M62 52 L60 32 L78 44 Z' fill='#E8A55E' stroke='#8A5A2B' stroke-width='2.5' stroke-linejoin='round'/>"
                + "<path d='M64 45 q8 4 12 0' stroke='#3D3522' stroke-width='2.6' fill='none' stroke-linecap='round'/>"
                + "<path d='M84 47 q6 4 11 0' stroke='#3D3522' stroke-width='2.6' fill='none' stroke-linecap='round'/>"
                + "<ellipse cx='80' cy='56' rx='4' ry='2.6' fill='#D9777A'/>"
                + "<path d='M136 54 q28 -4 26 14 q-2 10 -20 8' stroke='#8A5A2B' stroke-width='9' fill='none' stroke-linecap='round'/>"
                + "<path d='M136 54 q28 -4 26 14 q-2 10 -20 8' stroke='#F0B26E' stroke-width='5' fill='none' stroke-linecap='round'/>"
                + "<g class='zzz' fill='#7A6F55' font-family='Fraunces, Georgia, serif' font-weight='700'>"
                + "<text x='112' y='36' font-size='16'>z</text><text x='126' y='24' font-size='12'>z</text><text x='136' y='14' font-size='9'>z</text></g>"
                + "</svg>");
    }

    /** Papan nama kayu di atas sidebar. */
    static Html signboardIcon() {
        return paw(22, "#FBF4DF");
    }

    /**
     * Latar penuh layar untuk halaman login/register. Lapisan bukit memakai preserveAspectRatio="none"
     * agar lekukannya selalu membentang dari tepi kiri ke kanan di semua ukuran layar; awan berupa
     * elemen CSS (tidak ikut melar) dan dekorasi (pinus, tenda, jejak kaki) memakai skala seragam.
     */
    static Html authScene() {
        return svg("<div class='pc-auth-scene' aria-hidden='true'>"
                + "<svg class='pc-hills' xmlns='http://www.w3.org/2000/svg' viewBox='0 0 1440 900' width='100%' height='100%' "
                + "preserveAspectRatio='none'>"
                + "<path d='M0 560 Q240 440 520 520 T1040 500 T1440 470 V900 H0Z' fill='#DCE5CD'/>"
                + "<path d='M0 640 Q300 540 620 620 T1180 590 T1440 600 V900 H0Z' fill='#C4D4B0'/>"
                + "<path d='M0 740 Q260 660 560 730 T1100 700 T1440 720 V900 H0Z' fill='#A8BF92'/>"
                + "</svg>"
                + "<div class='pc-cloud c1'></div><div class='pc-cloud c2'></div><div class='pc-cloud c3'></div>"
                + "<svg class='pc-decor' xmlns='http://www.w3.org/2000/svg' viewBox='0 0 1440 900' width='100%' height='100%' "
                + "preserveAspectRatio='xMidYMax meet'>"
                + "<g fill='#8FA97B' opacity='.9'>"
                + "<g transform='translate(300 760) rotate(-20) scale(1.1)'>" + PAW_PATH + "</g>"
                + "<g transform='translate(360 738) rotate(-14) scale(1.1)'>" + PAW_PATH + "</g>"
                + "<g transform='translate(424 720) rotate(-8) scale(1.1)'>" + PAW_PATH + "</g>"
                + "<g transform='translate(492 710) rotate(-2) scale(1.1)'>" + PAW_PATH + "</g></g>"
                + pine(150, 700, 1.2) + pine(230, 730, 0.85) + pine(1250, 690, 1.3) + pine(1330, 725, 0.9) + pine(1180, 735, 0.7)
                + "<g transform='translate(1020 700)'><path d='M0 90 L70 0 L140 90 Z' fill='#F1D9A4' stroke='#B98F4C' stroke-width='3' stroke-linejoin='round'/>"
                + "<path d='M70 0 L48 90 H92 Z' fill='#C8704A' stroke='#9A4F2E' stroke-width='3' stroke-linejoin='round'/>"
                + "<path d='M70 -2 V-22 L88 -16 L70 -10' fill='#4C7C59' stroke='#2F4836' stroke-width='2'/>"
                + "<g transform='translate(98 62) scale(.9)'>" + PAW_PATH + "</g></g>"
                + "<g><circle cx='620' cy='820' r='6' fill='#F6E7B4'/><circle cx='640' cy='832' r='5' fill='#F8DFC8'/>"
                + "<circle cx='880' cy='810' r='6' fill='#F8DFC8'/><circle cx='900' cy='826' r='5' fill='#F6E7B4'/>"
                + "<circle cx='140' cy='840' r='6' fill='#F6E7B4'/></g>"
                + "<g class='pc-butterfly' transform='translate(330 520)'><ellipse cx='-8' cy='0' rx='9' ry='6' fill='#F8DFC8' stroke='#C8704A' stroke-width='1.5'/>"
                + "<ellipse cx='8' cy='0' rx='9' ry='6' fill='#F6E7B4' stroke='#C99A2E' stroke-width='1.5'/><rect x='-1' y='-5' width='2' height='10' rx='1' fill='#3D3522'/></g>"
                + "<g class='pc-butterfly' transform='translate(1110 480)'><ellipse cx='-7' cy='0' rx='8' ry='5' fill='#D8EBD8' stroke='#4C7C59' stroke-width='1.5'/>"
                + "<ellipse cx='7' cy='0' rx='8' ry='5' fill='#F6E7B4' stroke='#C99A2E' stroke-width='1.5'/><rect x='-1' y='-4' width='2' height='8' rx='1' fill='#3D3522'/></g>"
                + "</svg></div>");
    }

    private static String pine(int x, int y, double scale) {
        return "<g transform='translate(" + x + " " + y + ") scale(" + scale + ")'>"
                + "<rect x='-5' y='40' width='10' height='22' rx='3' fill='#8A6A43'/>"
                + "<path d='M0 -40 L26 0 H-26Z' fill='#4C7C59'/><path d='M0 -22 L32 26 H-32Z' fill='#3F6A4B'/>"
                + "<path d='M0 -4 L38 46 H-38Z' fill='#345A3F'/></g>";
    }

    static Html bannerBackground() {
        return svg("<div class='pc-banner-background' aria-hidden='true'></div>");
    }

    static Div petCareBanner(Component bannerText) {
        Div banner = new Div(
                bannerBackground(),
                bannerSun(),
                bannerCloud("one"),
                bannerCloud("two"),
                bannerLeaf("left"),
                bannerLeaf("right"),
                bannerButterfly(),
                bannerDog(),
                bannerCat(),
                bannerRabbit(),
                bannerText
        );
        banner.addClassNames("pc-banner", "pc-banner-petcare");
        return banner;
    }

    static Html bannerScene() {
        return svg("<svg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 900 140' preserveAspectRatio='none' aria-hidden='true'>"
                + "<rect width='900' height='140' fill='#F7F3E6'/>"
                + "<g opacity='.95'><ellipse cx='520' cy='34' rx='38' ry='10' fill='#FFFDF4'/><circle cx='505' cy='28' r='12' fill='#FFFDF4'/>"
                + "<circle cx='532' cy='24' r='14' fill='#FFFDF4'/></g>"
                + "<path d='M380 104 Q560 60 720 96 T900 84 V140 H380Z' fill='#DCE5CD'/>"
                + "<path d='M420 124 Q620 90 800 118 T900 112 V140 H420Z' fill='#C4D4B0'/>"
                + pine(640, 62, 0.7) + pine(700, 76, 0.5) + pine(820, 58, 0.8) + pine(870, 78, 0.5)
                + "<g fill='#8FA97B'><g transform='translate(560 112) rotate(-12) scale(.7)'>" + PAW_PATH + "</g>"
                + "<g transform='translate(594 104) rotate(-8) scale(.7)'>" + PAW_PATH + "</g></g>"
                + "<path d='M0 0 H420 Q330 0 300 70 Q250 140 0 140Z' fill='#F7F3E6'/>"
                + "</svg>");
    }

    static Html bannerSun() {
        return svg("<svg class='pc-banner-sun' xmlns='http://www.w3.org/2000/svg' viewBox='0 0 48 48' width='48' height='48' aria-hidden='true'>"
                + "<circle cx='24' cy='24' r='22' fill='#F6D991' opacity='.38'/>"
                + "<circle cx='24' cy='24' r='15' fill='#F4D486'/></svg>");
    }

    static Html bannerCloud(String position) {
        return svg("<svg class='pc-banner-cloud pc-banner-cloud-" + position
                + "' xmlns='http://www.w3.org/2000/svg' viewBox='0 0 120 68' width='120' height='68' "
                + "preserveAspectRatio='xMidYMid meet' overflow='visible' aria-hidden='true'>"
                + "<g fill='#FFFDF5' opacity='.92'>"
                + "<ellipse cx='60' cy='48' rx='47' ry='16'/>"
                + "<circle cx='38' cy='39' r='18'/><circle cx='59' cy='30' r='24'/><circle cx='84' cy='39' r='19'/>"
                + "</g>"
                + "</svg>");
    }

    static Html bannerDog() {
        return svg("<svg class='pc-banner-animal pc-banner-dog' xmlns='http://www.w3.org/2000/svg' viewBox='0 0 150 175' width='150' height='175' "
                + "preserveAspectRatio='xMidYMax meet' aria-hidden='true'>"
                + "<g class='pc-banner-animal-art'>"
                + "<ellipse cx='75' cy='165' rx='43' ry='6' fill='#637C50' opacity='.26'/>"
                + "<path d='M44 118C32 110 18 111 13 121C7 133 20 142 40 136' fill='none' stroke='#9A704A' stroke-width='10' stroke-linecap='round'/>"
                + "<path d='M49 130v25a9 9 0 0 0 18 0v-25z' fill='#E9C990' stroke='#8B633D' stroke-width='2.5'/>"
                + "<path d='M87 130v25a9 9 0 0 0 18 0v-25z' fill='#E9C990' stroke='#8B633D' stroke-width='2.5'/>"
                + "<ellipse cx='77' cy='125' rx='39' ry='29' fill='#E9C990' stroke='#8B633D' stroke-width='3'/>"
                + "<path d='M49 59q-22-21-26 8q-2 31 22 38l14-28zm53 0q22-21 26 8q2 31-22 38l-14-28z' fill='#A6754D' stroke='#765436' stroke-width='3' stroke-linejoin='round'/>"
                + "<path d='M75 29c-27 0-43 20-42 49q1 35 42 39q41-4 42-39c1-29-15-49-42-49z' fill='#E9C990' stroke='#8B633D' stroke-width='3'/>"
                + "<path d='M48 43q12-19 31-16q16 2 24 17q-16-7-29 1q-12-8-26-2z' fill='#C99B62'/>"
                + "<ellipse cx='59' cy='69' rx='4.4' ry='5.5' fill='#3D3522'/><ellipse cx='91' cy='69' rx='4.4' ry='5.5' fill='#3D3522'/>"
                + "<circle cx='60.5' cy='67' r='1.7' fill='#FFFDF5'/><circle cx='92.5' cy='67' r='1.7' fill='#FFFDF5'/>"
                + "<ellipse cx='75' cy='89' rx='21' ry='15' fill='#FFF0D7'/>"
                + "<path d='M69 83q6-7 12 0q-1 7-6 7q-5 0-6-7z' fill='#503B2C'/>"
                + "<path d='M75 90v6m0 0q-6 7-12 2m12-2q6 7 12 2' fill='none' stroke='#765436' stroke-width='2.5' stroke-linecap='round'/>"
                + "<ellipse cx='51' cy='86' rx='7' ry='4' fill='#E89B84' opacity='.75'/><ellipse cx='99' cy='86' rx='7' ry='4' fill='#E89B84' opacity='.75'/>"
                + "<path d='M44 111q31 17 62 0' fill='none' stroke='#C8704A' stroke-width='8' stroke-linecap='round'/>"
                + "<path d='M75 116l6 7-6 8-6-8z' fill='#EFC65F' stroke='#A57A27' stroke-width='1.5'/>"
                + "</g></svg>");
    }

    static Html bannerCat() {
        return svg("<svg class='pc-banner-animal pc-banner-cat' xmlns='http://www.w3.org/2000/svg' viewBox='0 0 150 175' width='150' height='175' "
                + "preserveAspectRatio='xMidYMax meet' aria-hidden='true'>"
                + "<g class='pc-banner-animal-art'>"
                + "<ellipse cx='75' cy='165' rx='43' ry='6' fill='#637C50' opacity='.26'/>"
                + "<path d='M103 136c22 2 34-12 27-26c-5-10-15-9-19-1q12-1 10 9q-2 9-17 8' fill='none' stroke='#C98746' stroke-width='9' stroke-linecap='round' stroke-linejoin='round'/>"
                + "<path d='M50 130v25a9 9 0 0 0 18 0v-25z' fill='#F0B66F' stroke='#8A5A2B' stroke-width='2.5'/>"
                + "<path d='M84 130v25a9 9 0 0 0 18 0v-25z' fill='#F0B66F' stroke='#8A5A2B' stroke-width='2.5'/>"
                + "<ellipse cx='74' cy='125' rx='38' ry='29' fill='#F0B66F' stroke='#8A5A2B' stroke-width='3'/>"
                + "<path d='M37 59L34 20L62 43L77 39L94 43L119 20L115 62' fill='#F0B66F' stroke='#8A5A2B' stroke-width='3' stroke-linejoin='round'/>"
                + "<path d='M45 37l-3-10l13 11m51 0l11-11l-2 13' fill='#E98F88'/>"
                + "<ellipse cx='76' cy='71' rx='40' ry='38' fill='#F0B66F' stroke='#8A5A2B' stroke-width='3'/>"
                + "<path d='M65 37q10-8 21 0M48 54q7-4 13 0m31 0q7-4 13 0' fill='none' stroke='#C98746' stroke-width='3' stroke-linecap='round'/>"
                + "<ellipse cx='62' cy='69' rx='4' ry='5' fill='#3D3522'/><ellipse cx='90' cy='69' rx='4' ry='5' fill='#3D3522'/>"
                + "<circle cx='63.5' cy='67.5' r='1.5' fill='#FFFDF5'/><circle cx='91.5' cy='67.5' r='1.5' fill='#FFFDF5'/>"
                + "<ellipse cx='76' cy='88' rx='19' ry='13' fill='#FBE7CC'/><path d='M72 82h8l-4 5z' fill='#D9777A'/>"
                + "<path d='M76 87v6m0 0q-5 5-10 1m10-1q5 5 10 1' fill='none' stroke='#8A5A2B' stroke-width='2' stroke-linecap='round'/>"
                + "<ellipse cx='50' cy='86' rx='6' ry='3.5' fill='#E89B84' opacity='.75'/><ellipse cx='102' cy='86' rx='6' ry='3.5' fill='#E89B84' opacity='.75'/>"
                + "<path d='M58 110q18 12 36 0' fill='none' stroke='#C8704A' stroke-width='7' stroke-linecap='round'/>"
                + "<path d='M76 114l5 6-5 7-5-7z' fill='#EFC65F' stroke='#A57A27' stroke-width='1.4'/>"
                + "</g></svg>");
    }

    static Html bannerRabbit() {
        return svg("<svg class='pc-banner-animal pc-banner-rabbit' xmlns='http://www.w3.org/2000/svg' viewBox='0 0 150 175' width='150' height='175' "
                + "preserveAspectRatio='xMidYMax meet' aria-hidden='true'>"
                + "<g class='pc-banner-animal-art'>"
                + "<ellipse cx='75' cy='165' rx='43' ry='6' fill='#637C50' opacity='.26'/>"
                + "<circle cx='117' cy='143' r='9' fill='#FFFDF8' stroke='#AAA08F' stroke-width='2'/>"
                + "<path d='M51 130v25a9 9 0 0 0 18 0v-25z' fill='#F7F1E5' stroke='#AAA08F' stroke-width='2.5'/>"
                + "<path d='M85 130v25a9 9 0 0 0 18 0v-25z' fill='#F7F1E5' stroke='#AAA08F' stroke-width='2.5'/>"
                + "<ellipse cx='77' cy='125' rx='36' ry='29' fill='#F7F1E5' stroke='#AAA08F' stroke-width='3'/>"
                + "<path d='M54 61q-14-62 7-57q18 4 16 54m7 1q0-60 19-58q18 3 7 67' fill='#F7F1E5' stroke='#AAA08F' stroke-width='3' stroke-linejoin='round'/>"
                + "<path d='M62 50q-8-36-2-37q9 2 10 36m26-1q2-38 10-36q6 3-2 40' fill='#E9A9A3'/>"
                + "<ellipse cx='76' cy='78' rx='39' ry='36' fill='#F7F1E5' stroke='#AAA08F' stroke-width='3'/>"
                + "<ellipse cx='62' cy='76' rx='4' ry='5' fill='#3D3522'/><ellipse cx='90' cy='76' rx='4' ry='5' fill='#3D3522'/>"
                + "<circle cx='63.5' cy='74.5' r='1.5' fill='#FFFDF5'/><circle cx='91.5' cy='74.5' r='1.5' fill='#FFFDF5'/>"
                + "<ellipse cx='76' cy='94' rx='18' ry='12' fill='#FFFDF8'/><path d='M72 88h8l-4 5z' fill='#D98B91'/>"
                + "<path d='M76 93v5m0 0q-5 5-10 1m10-1q5 5 10 1' fill='none' stroke='#8D796C' stroke-width='2' stroke-linecap='round'/>"
                + "<ellipse cx='51' cy='92' rx='6' ry='3.5' fill='#E89B84' opacity='.65'/><ellipse cx='101' cy='92' rx='6' ry='3.5' fill='#E89B84' opacity='.65'/>"
                + "<path d='M61 111q15 9 30 0' fill='none' stroke='#C8704A' stroke-width='7' stroke-linecap='round'/>"
                + "<path d='M76 115l5 6-5 7-5-7z' fill='#EFC65F' stroke='#A57A27' stroke-width='1.4'/>"
                + "</g></svg>");
    }

    static Html bannerButterfly() {
        return svg("<svg class='pc-banner-butterfly' xmlns='http://www.w3.org/2000/svg' viewBox='0 0 64 48' width='64' height='48' "
                + "preserveAspectRatio='xMidYMid meet' overflow='visible' aria-hidden='true'>"
                + "<g class='pc-banner-butterfly-wings'>"
                + "<ellipse cx='20' cy='21' rx='13' ry='10' fill='#F8C7A7' stroke='#C8704A' stroke-width='1.5'/>"
                + "<ellipse cx='44' cy='21' rx='13' ry='10' fill='#F6E7B4' stroke='#C99A2E' stroke-width='1.5'/>"
                + "<ellipse cx='23' cy='32' rx='8' ry='6' fill='#E9A9A3'/><ellipse cx='41' cy='32' rx='8' ry='6' fill='#D8EBD8'/>"
                + "</g><path d='M32 17v21m0-19q-5-8-10-7m10 7q5-8 10-7' fill='none' stroke='#3D3522' stroke-width='1.7' stroke-linecap='round'/>"
                + "</svg>");
    }

    static Html bannerLeaf(String position) {
        return svg("<svg class='pc-banner-leaf pc-banner-leaf-" + position
                + "' xmlns='http://www.w3.org/2000/svg' viewBox='0 0 40 40' width='40' height='40' aria-hidden='true'>"
                + "<path d='M5 34C5 17 14 6 34 5c0 18-10 29-29 29z' fill='#8FA97B' stroke='#55724C' stroke-width='1.5'/>"
                + "<path d='M6 34L27 12' fill='none' stroke='#DCE6CE' stroke-width='1.5' stroke-linecap='round'/>"
                + "</svg>");
    }
}
