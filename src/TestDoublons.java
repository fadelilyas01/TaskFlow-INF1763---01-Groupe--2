
public class TestDoublons {
    public static void main(String[] args) throws Exception {
        GestionnaireFichier fichier =
                new GestionnaireFichier("test_doublons.csv");

        try {
            fichier.chargerTaches();
            System.out.println("SUCCES : fichier chargé sans doublon");
        } catch (FichierCorrompuException e) {
            System.out.println("SUCCES : " + e.getMessage());
        }
    }
}

