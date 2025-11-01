import fr.ulille.but.sae2_02.graphes.Arete;
import fr.ulille.but.sae2_02.graphes.GrapheNonOrienteValue;

import java.io.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * La classe Platform représente une plateforme d'échange d'étudiants.
 * Elle permet d'importer des données à partir d'un fichier CSV, de filtrer les étudiants par pays,
 * d'effectuer l'affectation des couples d'étudiants, et d'exporter/importer les résultats.
 */
public class Platform implements Serializable {

    private ArrayList<Teenager> students;
    private final List<String> expectedHeaders = new ArrayList<>(
            Arrays.asList("FORENAME", "NAME", "COUNTRY", "BIRTH_DATE", "HOBBIES", "GUEST_ANIMAL_ALLERGY",
                    "HOST_HAS_ANIMAL", "GUEST_FOOD", "HOST_FOOD", "GENDER", "PAIR_GENDER", "HISTORY"));
    private List<Country> countries = new ArrayList<Country>(4);
    private ArrayList<Couple> couples;
    private LocalDateTime date;

    /**
     * Constructeur par défaut de la classe Platform.
     * Initialise les attributs students, date et couples, et charge un fichier de configuration automatique à un endroit prédéfini si il existe.
     */
    public Platform() {
        this.students = new ArrayList<Teenager>();
        this.date = LocalDateTime.of(LocalDate.now(), LocalTime.now());
        this.couples = new ArrayList<Couple>();
        File config = new File("./config.csv");
        if(config.exists()){
            try {
                this.loadConfig("./config.csv");
            } catch (InvalidFileStructure e) {
                e.printStackTrace();
            }
        }
        Teenager.increment = 0;
    }

    /**
     * Retourne la liste des étudiants.
     *
     * @return La liste des étudiants.
     */
    public ArrayList<Teenager> getStudents() {
        return this.students;
    }

    /**
     * Retourne la date de la plateforme.
     *
     * @return La date de la plateforme.
     */
    public LocalDateTime getDate() {
        return this.date;
    }

    /**
     * Importe les données à partir d'un fichier CSV.
     *
     * @param path Le chemin du fichier CSV.
     * @throws FileNotFoundException  Si le fichier n'est pas trouvé.
     * @throws InvalidFileStructure   Si la structure du fichier est invalide.
     */
    public void importCsv(String path) throws FileNotFoundException, InvalidFileStructure {
        Scanner sc = new Scanner(new File(path));
        sc.useDelimiter(";");
        String headerLine = sc.nextLine();
        String[] headers = headerLine.split(";");
        for (int i = 0; i < headers.length; i++) {
            headers[i] = removeQuotes(headers[i]);
        }
        if (!hasAllExpectedHeaders(headers, expectedHeaders)) {
            throw new InvalidFileStructure("Invalid headers: " + Arrays.toString(headers));
        }
        Map<String, String> dataMap;
        while (sc.hasNextLine()) {
            Teenager t;
            String line = sc.nextLine();
            String[] data = line.split(";");
            if (data.length < 10)
                throw new InvalidFileStructure("Invalid number of columns: " + line);
            dataMap = new HashMap<>();
            for (int i = 0; i < data.length; i++) {
                dataMap.put(headers[i], removeQuotes(data[i]));
            }
            // Skip Teenagers with essential data missing
            if ((dataMap.get("FORENAME").equals("") || dataMap.get("NAME").equals("")
                    || dataMap.get("COUNTRY").equals("") || dataMap.get("BIRTH_DATE").equals("")
                    || dataMap.get("GUEST_ANIMAL_ALLERGY").equals("") || dataMap.get("GENDER").equals(""))) {
                System.err.println("Invalid data: " + line);
                continue;
                // TODO : special treatment for invalid data?
            }
            String name = dataMap.get("FORENAME") + " " + dataMap.get("NAME");
            Country country = Country.valueOf(dataMap.get("COUNTRY"));
            if (!this.countries.contains(country))
                this.countries.add(country);
            LocalDate birthDate = LocalDate.parse(dataMap.get("BIRTH_DATE"));
            t = new Teenager(name, country, birthDate);
            Criterion guestAnimalEnergy = new Criterion(CriterionName.GUEST_ANIMAL_ALLERGY,
                    dataMap.get("GUEST_ANIMAL_ALLERGY"));
            Criterion hostHasAnimal = new Criterion(CriterionName.HOST_HAS_ANIMAL, dataMap.get("HOST_HAS_ANIMAL"));
            Criterion hostFood = new Criterion(CriterionName.HOST_FOOD, dataMap.get("HOST_FOOD"));
            Criterion gender = new Criterion(CriterionName.GENDER, dataMap.get("GENDER"));
            t.addCriterion(guestAnimalEnergy);
            t.addCriterion(hostHasAnimal);
            t.addCriterion(hostFood);
            t.addCriterion(gender);
            if (!dataMap.get("HOBBIES").equals("")) {
                Criterion hobbies = new Criterion(CriterionName.HOBBIES, dataMap.get("HOBBIES"));
                t.addCriterion(hobbies);
            }
            if (!dataMap.get("GUEST_FOOD").equals("")) {
                Criterion guestFood = new Criterion(CriterionName.GUEST_FOOD, dataMap.get("GUEST_FOOD"));
                t.addCriterion(guestFood);
            }
            if (dataMap.get("HISTORY") != null) {
                Criterion history = new Criterion(CriterionName.HISTORY, dataMap.get("HISTORY"));
                t.addCriterion(history);
            }
            if (data.length > 10 && !dataMap.get("PAIR_GENDER").equals("")) {
                Criterion pairGender = new Criterion(CriterionName.PAIR_GENDER, dataMap.get("PAIR_GENDER"));
                t.addCriterion(pairGender);
            }
            this.students.add(t);
        }
        sc.close();
    }

    /**
     * Filtre les étudiants par pays, en ne conservant que ceux des pays spécifiés.
     * Les étudiants des autres pays sont supprimés de la liste.
     * Si l'un des pays a plus d'étudiants que l'autre, les étudiants en surplus sont également supprimés.
     *
     * @param c1 Le premier pays.
     * @param c2 Le deuxième pays.
     */
    public void filterCountries(Country c1, Country c2) {
        students.removeIf(t -> (!t.getNationality().equals(c1) && !t.getNationality().equals(c2)));
        this.repopulate(c1, c2);
        countries.clear();
        countries.add(c1);
        countries.add(c2);
    }

    /**
     * Repopule la liste d'étudiants en ajoutant des étudiants fantômes pour équilibrer le nombre d'étudiants des pays c1 et c2.
     * Les étudiants fantômes sont des étudiants fictifs qui n'ont pas été affectés.
     *
     * @param c1 le pays 1
     * @param c2 le pays 2
     */
    private void repopulate(Country c1, Country c2){
        int ic1 = getStudentsByCountry(c1).size();
        int ic2 = getStudentsByCountry(c2).size();
        int difference = Math.abs(ic1 - ic2);
        if (ic1 > ic2) {
            for(int i=0; i<difference;i++){
                Teenager Ghost = new Teenager("Aucune affectation", c2, LocalDate.now());
                Ghost.addCriterion(new Criterion(CriterionName.GHOST, "yes"));
                this.students.add(Ghost);
            }
        } else if (ic2 > ic1) {
            for(int i=0; i<difference;i++){
                Teenager Ghost = new Teenager("Aucune affectation", c1, LocalDate.now());
                Ghost.addCriterion(new Criterion(CriterionName.GHOST, "yes"));
                this.students.add(Ghost);
            }
        }
    }

    /**
     * Supprime un certain nombre d'étudiants d'un pays spécifié.
     * @param country le pays
     * @param count le nombre d'étudiants à supprimer
     */
    public void removeStudents(Country country, int count) {
        int removed = 0;
        Iterator<Teenager> iterator = students.iterator();
        while (iterator.hasNext() && removed < count) {
            Teenager student = iterator.next();
            if (student.getNationality().equals(country)) {
                iterator.remove();
                removed++;
            }
        }
    }

    /**
     * Ajoute les couples d'étudiants spécifiés à la liste des couples.
     * @param affectations la liste des couples d'étudiants à ajouter
     */
    void addCouples(List<Arete<Teenager>> affectations) {
        for (Arete<Teenager> a : affectations) {
            this.couples.add(new Couple(a.getExtremite1(), a.getExtremite2()));
        }
    }

    /**
     * Retourne une liste d'étudiants appartenant au pays spécifié.
     *
     * @param c le pays pour lequel on souhaite obtenir la liste d'étudiants
     * @return une liste d'étudiants appartenant au pays spécifié
     */
    public ArrayList<Teenager> getStudentsByCountry(Country c) {
        ArrayList<Teenager> studentsFromCountry = new ArrayList<Teenager>();
        for (Teenager t : students) {
            if (t.getNationality().equals(c)) {
                studentsFromCountry.add(t);
            }
        }
        return studentsFromCountry;
    }

    /**
     * Retourne la liste des pays impliqués dans l'affectation des étudiants.
     * @return la liste des pays
     */
    public List<Country> getCountries() {
        return this.countries;
    }

    /**
     * Vérifie si le fichier CSV a tous les en-têtes attendus.
     * @param headers les en-têtes du fichier CSV
     * @param expectedHeaders les en-têtes attendus
     * @return true si tous les en-têtes attendus sont présents, sinon false
     */
    private static boolean hasAllExpectedHeaders(String[] headers, List<String> expectedHeaders) {
        Set<String> headerSet = new HashSet<>(Arrays.asList(headers));
        for (String expectedHeader : expectedHeaders) {
            if (!headerSet.contains(expectedHeader)) {
                return false;
            }
        }
        return true;
    }

    /**
     * Supprime les guillemets entourant une valeur si présents.
     * @param value la valeur à traiter
     * @return la valeur sans les guillemets
     */
    private static String removeQuotes(String value) {
        if (value.startsWith("\"") && value.endsWith("\"")) {
            value = value.substring(1, value.length() - 1);
        }
        return value;
    }

    /**
     * Retourne le nom de la plateforme.
     * Si la liste des pays est vide, retourne la date au format "dd/MM/yyyy HH:mm:ss".
     * Sinon, retourne la date au format "dd/MM/yyyy HH:mm:ss" suivie des pays impliqués,
     * du nombre d'étudiants et du mot "étudiants".
     *
     * @return le nom de la plateforme
     */
    public String getName() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
        if (this.countries.isEmpty()) {
            return this.date.format(formatter);
        } else {
            return this.date.format(formatter) + ": " + this.countries.get(0).toString() + " - "
                    + this.countries.get(1).toString() + ": " + this.students.size() + " étudiants";
        }
    }

    /**
     * Affecte un couple d'étudiants.
     * Si les étudiants spécifiés sont présents dans la liste des étudiants,
     * crée un nouveau couple avec eux, l'ajoute à la liste des couples
     * et les retire de la liste des étudiants.
     *
     * @param host  l'étudiant hôte de l'échange
     * @param guest l'étudiant invité de l'échange
     */
    public void affect(Teenager host, Teenager guest) {
        if (this.students.containsAll(Arrays.asList(host, guest))) {
            this.couples.add(new Couple(host, guest));
            this.students.removeAll(Arrays.asList(host, guest));
        }
    }

    /**
     * Retourne la liste des couples d'étudiants.
     *
     * @return la liste des couples d'étudiants
     */
    public ArrayList<Couple> getCouples() {
        return this.couples;
    }

    /**
     * Effectue l'affectation des couples d'étudiants en utilisant les pays impliqués dans la plateforme.
     * Cette méthode utilise les méthodes auxiliaires getStudentsByCountry, newGraph et resultatCalcul de la classe AffectationUtil.
     * Les couples calculés sont ajoutés à la liste des couples de la plateforme.
     *
     * @throws InvalidCriterionName si le critère utilisé pour l'affectation est invalide
     */
    public void proceedAffectation() throws InvalidCriterionName {
        repopulate(countries.get(0), countries.get(1));
        ArrayList<Teenager> list1 = this.getStudentsByCountry(this.getCountries().get(0));
        ArrayList<Teenager> list2 = this.getStudentsByCountry(this.getCountries().get(1));
        GrapheNonOrienteValue<Teenager> graph = AffectationUtil.newGraph(list1, list2);
        List<Arete<Teenager>> res = AffectationUtil.resultatCalcul(graph, list1, list2);
        this.addCouples(res);
    }

    /**
     * Effectue l'affectation des couples d'étudiants en utilisant les pays impliqués dans la plateforme.
     * Cette méthode utilise les méthodes auxiliaires getStudentsByCountry, newGraph et resultatCalcul de la classe AffectationUtil.
     * Les couples calculés sont ajoutés à la liste des couples de la plateforme.
     * Les étudiants spécifiés dans la liste ignoreStudents sont ignorés lors de l'affectation.
     * Les couples existants qui contiennent un étudiant de la liste ignoreStudents sont supprimés.
     *
     * @param ignoreStudents la liste des étudiants à ignorer lors de l'affectation
     * @throws InvalidCriterionName si le critère utilisé pour l'affectation est invalide
     */
    public void proceedAffectation(ArrayList<Teenager> ignoreStudents) throws InvalidCriterionName {
        repopulate(countries.get(0), countries.get(1));
        ArrayList<Teenager> list1 = this.getStudentsByCountry(this.getCountries().get(0));
        ArrayList<Teenager> list2 = this.getStudentsByCountry(this.getCountries().get(1));
        list1.removeAll(ignoreStudents);
        list2.removeAll(ignoreStudents);
        this.couples.removeIf(c -> !ignoreStudents.contains(c.getHost()) && !ignoreStudents.contains(c.getGuest()));
        GrapheNonOrienteValue<Teenager> graph = AffectationUtil.newGraph(list1, list2);
        List<Arete<Teenager>> res = AffectationUtil.resultatCalcul(graph, list1, list2);
        this.addCouples(res);
    }

    /**
     * Ajoute un étudiant à la liste des étudiants.
     * @param t l'étudiant à ajouter
     */
    public void addStudent(Teenager t) {
        this.students.add(t);
    }

    /**
     * Ajoute une liste d'étudiants à la liste des étudiants.
     * @param t la liste d'étudiants à ajouter
     */
    public void addStudents(List<Teenager> t) {
        this.students.addAll(t);
    }

    /**
     * Ajoute un pays à la liste des pays impliqués dans l'affectation des étudiants.
     * @param c le pays à ajouter
     */
    public void addCountry(Country c) {
        this.countries.add(c);
    }

    /**
     * Exporte les résultats de l'affectation des couples dans un fichier CSV.
     * @param path le chemin du fichier de sortie
     */
    public void exportResult(String path) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(path))) {
            writer.write("HOST;GUEST");
            writer.newLine();
            for (Couple couple : couples) {
                String line = couple.getHost().getId() + ";" + couple.getGuest().getId();
                writer.write(line);
                writer.newLine();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Importe les résultats de l'affectation des couples à partir d'un fichier CSV.
     * @param path le chemin du fichier CSV
     */
    public void importResult(String path) {
        couples.clear();
        try (BufferedReader reader = new BufferedReader(new FileReader(path))) {
            String line;
            reader.readLine();
            while ((line = reader.readLine()) != null) {
                String[] ids = line.split(";");
                if (ids.length != 2) {
                    System.err.println("Invalid line in CSV: " + line);
                    continue;
                }
                int hostId, guestId;
                try {
                    hostId = Integer.parseInt(ids[0]);
                    guestId = Integer.parseInt(ids[1]);
                } catch (NumberFormatException e) {
                    System.err.println("Invalid ID in CSV: " + line);
                    continue;
                }

                Teenager host = null, guest = null;
                for (Teenager student : students) {
                    if (student.getId() == hostId) {
                        host = student;
                    } else if (student.getId() == guestId) {
                        guest = student;
                    }

                    if (host != null && guest != null) {
                        couples.add(new Couple(host, guest));
                        break;
                    }
                }

                if (host == null || guest == null) {
                    System.err.println("Teenagers not found for IDs: " + line);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Charge la configuration à partir d'un fichier.
     *
     * @param path le chemin du fichier de configuration
     * @throws InvalidFileStructure si la structure du fichier de configuration est invalide
     */
    public void loadConfig(String path) throws InvalidFileStructure {
        try (BufferedReader reader = new BufferedReader(new FileReader(path))) {
            if (!reader.readLine().equals("IMPORT_FILE;FILTER_TEENAGERS;MIN_AGE;HOST_COUNTRY;GUEST_COUNTRY")) {
                throw new InvalidFileStructure("Invalid config file structure!");
            }
            String line = reader.readLine();
            String[] values = line.split(";");
            importCsv(values[0]);
            if(values[1] != null && values[1].equals("yes")) {
                if(values[3] != null && values[4] != null) {
                    filterCountries(Country.valueOf(values[3]), Country.valueOf(values[4]));
                }
                if(values[2] != null){
                    int minAge = Integer.parseInt(values[2]);
                    students.removeIf(t -> (LocalDate.now().getYear() - t.getBirthYear()) < minAge);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}

