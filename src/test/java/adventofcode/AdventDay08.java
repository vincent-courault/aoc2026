package adventofcode;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.URISyntaxException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class AdventDay08 extends Commun {


    @Test
    public void etape1_exemple() throws URISyntaxException, IOException {
        List<String> inputs = lectureDuFichier(this, true);
        assertEquals("dceacbed", traitement(inputs));
    }

    @Test
    public void etape1() throws IOException, URISyntaxException {
        List<String> inputs = lectureDuFichier(this, false);
        assertEquals("pdtcsgcmgdtcmwpd", traitement(inputs));
    }

    @Test
    public void etape2_exemple() throws URISyntaxException, IOException {
        List<String> inputs = lectureDuFichier(this, true);
        assertEquals("edebcaac", traitementEtape2(inputs));
    }

    @Test
    public void etape2() throws IOException, URISyntaxException {
        List<String> inputs = lectureDuFichier(this, false);
        assertEquals("wpdtmcsgwpddgmwp", traitementEtape2(inputs));
    }

    public String traitement(List<String> inputs) {
        String resultat = "";
        String seed = inputs.get(0).split(" ")[1];
        int passwordStart = Integer.parseInt(inputs.get(1).split(" ")[2]);
        int passwordLength = Integer.parseInt(inputs.get(2).split(" ")[2]);

        String password;
        int count=1;
        StringBuilder passwordBuilder = new StringBuilder(seed);
        while (passwordBuilder.length() < passwordStart+passwordLength) {
            passwordBuilder.append(new StringBuilder(passwordBuilder.substring(count - 1, count - 1 + count)).reverse());
            count++;
        }
        password = passwordBuilder.toString();
        resultat = password.substring(passwordStart-1, passwordStart -1 + passwordLength);
        System.out.println(this.getClass().getSimpleName() + " " + name + " : " + resultat);
        return resultat;
    }

    public String traitementEtape2(List<String> inputs) {
        String seed = inputs.get(0).split(" ")[1];
        long passwordStart = Long.parseLong(inputs.get(1).split(" ")[2])
                + 100_000_000_000_000L;
        int passwordLength = Integer.parseInt(inputs.get(2).split(" ")[2]);

        StringBuilder resultat = new StringBuilder(passwordLength);
        for (int i = 0; i < passwordLength; i++) {
            resultat.append(caractereA(seed, passwordStart - 1 + i));
        }
        return resultat.toString();
    }

    private char caractereA(String seed, long index) {
        while (index >= seed.length()) {
            // Trouve le numéro du bloc contenant cet index.
            long bas = 1;
            long haut = 1;
            while (finBloc(seed.length(), haut) <= index) {
                haut *= 2;
            }
            //on travaille par dichotomie
            while (bas < haut) {
                long milieu = bas + (haut - bas) / 2;
                if (finBloc(seed.length(), milieu) > index) {
                    haut = milieu;
                } else {
                    bas = milieu + 1;
                }
            }

            long n = bas;
            long debutBloc = seed.length() + (n - 1) * n / 2;
            long positionDansBloc = index - debutBloc;

            // Si positionDansBloc vaut p, alors l’index source est 2n-2-p.
            // C’est l’effet de l’inversion :
            // dans un bloc de taille 4, par exemple, les positions du bloc correspondent aux anciens index 6, 5, 4, 3.

            index = 2 * n - 2 - positionDansBloc;
        }
        return seed.charAt((int) index);
    }

    // somme des n premiers entiers = n * (n + 1) / 2
    private long finBloc(int seedLength, long n) {
        return seedLength + n * (n + 1) / 2;
    }

}
