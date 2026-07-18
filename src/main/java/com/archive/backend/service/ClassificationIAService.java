package com.archive.backend.service;

import com.archive.backend.dto.ClassificationResultDto;
import com.archive.backend.model.TypeArchive;
import com.archive.backend.repository.TypeArchiveRepository;
import org.springframework.stereotype.Service;

import java.text.Normalizer;
import java.util.*;

/**
 * 🧠 SERVICE IA — CLASSIFICATION AUTOMATIQUE DES ARCHIVES
 *
 * Adapté au contexte réel de POULINA GROUP HOLDING
 * (Groupe agroalimentaire tunisien - aviculture, produits laitiers, etc.)
 *
 * Approche : NLP par mots-clés pondérés (Rule-Based AI)
 */
@Service
public class ClassificationIAService {

    private final TypeArchiveRepository typeArchiveRepository;

    public ClassificationIAService(TypeArchiveRepository typeArchiveRepository) {
        this.typeArchiveRepository = typeArchiveRepository;
    }

    /**
     * 📚 DICTIONNAIRE DE MOTS-CLÉS PONDÉRÉS
     * Adapté au contexte Poulina Group Holding
     */
    private static final Map<String, Map<String, Integer>> DICTIONNAIRE = new HashMap<>();

    static {
        // ══════════════════════════════════════
        // 💰 FACTURE COMMERCIALE
        // ══════════════════════════════════════
        Map<String, Integer> facture = new HashMap<>();
        facture.put("facture", 10);
        facture.put("invoice", 10);
        facture.put("montant ht", 8);
        facture.put("montant ttc", 8);
        facture.put("tva", 7);
        facture.put("total ht", 7);
        facture.put("total ttc", 7);
        facture.put("date d'echeance", 6);
        facture.put("reglement", 5);
        facture.put("fournisseur", 4);
        facture.put("client", 3);
        DICTIONNAIRE.put("Facture Commerciale", facture);

        // ══════════════════════════════════════
        // 📦 BON DE LIVRAISON
        // ══════════════════════════════════════
        Map<String, Integer> bonLivraison = new HashMap<>();
        bonLivraison.put("bon de livraison", 10);
        bonLivraison.put("bl", 8);
        bonLivraison.put("livraison", 8);
        bonLivraison.put("livre", 6);
        bonLivraison.put("transporteur", 7);
        bonLivraison.put("quantite livree", 7);
        bonLivraison.put("expedition", 6);
        bonLivraison.put("destination", 4);
        bonLivraison.put("colis", 5);
        DICTIONNAIRE.put("Bon de Livraison", bonLivraison);

        // ══════════════════════════════════════
        // 📝 CONTRAT COMMERCIAL
        // ══════════════════════════════════════
        Map<String, Integer> contratCommercial = new HashMap<>();
        contratCommercial.put("contrat commercial", 10);
        contratCommercial.put("contrat fourniture", 10);
        contratCommercial.put("contrat vente", 10);
        contratCommercial.put("clauses", 7);
        contratCommercial.put("partenariat", 7);
        contratCommercial.put("conditions generales", 7);
        contratCommercial.put("engagement", 5);
        contratCommercial.put("fournisseur", 5);
        contratCommercial.put("client", 5);
        contratCommercial.put("resiliation", 6);
        DICTIONNAIRE.put("Contrat Commercial", contratCommercial);

        // ══════════════════════════════════════
        // 👔 CONTRAT DE TRAVAIL
        // ══════════════════════════════════════
        Map<String, Integer> contratTravail = new HashMap<>();
        contratTravail.put("contrat de travail", 10);
        contratTravail.put("cdi", 10);
        contratTravail.put("cdd", 10);
        contratTravail.put("stage", 8);
        contratTravail.put("embauche", 8);
        contratTravail.put("recrutement", 7);
        contratTravail.put("periode d'essai", 8);
        contratTravail.put("employe", 5);
        contratTravail.put("salaire", 5);
        contratTravail.put("poste", 4);
        DICTIONNAIRE.put("Contrat de Travail", contratTravail);

        // ══════════════════════════════════════
        // 💵 BULLETIN DE PAIE
        // ══════════════════════════════════════
        Map<String, Integer> bulletinPaie = new HashMap<>();
        bulletinPaie.put("bulletin de paie", 10);
        bulletinPaie.put("fiche de paie", 10);
        bulletinPaie.put("salaire", 8);
        bulletinPaie.put("cnss", 10);
        bulletinPaie.put("net a payer", 8);
        bulletinPaie.put("brut", 6);
        bulletinPaie.put("cotisations", 6);
        bulletinPaie.put("prime", 5);
        bulletinPaie.put("indemnite", 5);
        bulletinPaie.put("employe", 4);
        DICTIONNAIRE.put("Bulletin de Paie", bulletinPaie);

        // ══════════════════════════════════════
        // 🐔 CERTIFICAT SANITAIRE (Contexte Poulina)
        // ══════════════════════════════════════
        Map<String, Integer> sanitaire = new HashMap<>();
        sanitaire.put("certificat sanitaire", 10);
        sanitaire.put("vaccination", 10);
        sanitaire.put("veterinaire", 10);
        sanitaire.put("onssa", 10);
        sanitaire.put("sante animale", 8);
        sanitaire.put("elevage", 6);
        sanitaire.put("volaille", 7);
        sanitaire.put("cheptel", 6);
        sanitaire.put("poulet", 6);
        sanitaire.put("oeufs", 5);
        sanitaire.put("abattoir", 7);
        sanitaire.put("newcastle", 8);
        DICTIONNAIRE.put("Certificat Sanitaire", sanitaire);

        // ══════════════════════════════════════
        // 🔬 RAPPORT QUALITÉ HACCP
        // ══════════════════════════════════════
        Map<String, Integer> rapportQualite = new HashMap<>();
        rapportQualite.put("controle qualite", 10);
        rapportQualite.put("haccp", 10);
        rapportQualite.put("iso", 8);
        rapportQualite.put("iso 22000", 10);
        rapportQualite.put("analyse", 6);
        rapportQualite.put("conforme", 5);
        rapportQualite.put("non conforme", 7);
        rapportQualite.put("tracabilite", 8);
        rapportQualite.put("lot n", 6);
        rapportQualite.put("date de peremption", 5);
        rapportQualite.put("audit", 6);
        rapportQualite.put("securite alimentaire", 8);
        DICTIONNAIRE.put("Rapport Qualité HACCP", rapportQualite);

        // ══════════════════════════════════════
        // 💼 RAPPORT FINANCIER
        // ══════════════════════════════════════
        Map<String, Integer> financier = new HashMap<>();
        financier.put("bilan", 10);
        financier.put("compte de resultat", 10);
        financier.put("budget", 8);
        financier.put("chiffre d'affaires", 8);
        financier.put("benefice", 6);
        financier.put("perte", 6);
        financier.put("trimestre", 5);
        financier.put("exercice", 5);
        financier.put("previsionnel", 7);
        financier.put("actif", 5);
        financier.put("passif", 5);
        financier.put("tresorerie", 7);
        financier.put("rentabilite", 6);
        DICTIONNAIRE.put("Rapport Financier", financier);

        // ══════════════════════════════════════
        // ⚖️ DOCUMENT JURIDIQUE
        // ══════════════════════════════════════
        Map<String, Integer> juridique = new HashMap<>();
        juridique.put("statuts", 10);
        juridique.put("proces-verbal", 10);
        juridique.put("proces verbal", 10);
        juridique.put("pv", 7);
        juridique.put("assemblee generale", 10);
        juridique.put("ag", 6);
        juridique.put("conseil d'administration", 9);
        juridique.put("juridique", 7);
        juridique.put("tribunal", 8);
        juridique.put("avocat", 7);
        juridique.put("notaire", 7);
        juridique.put("contentieux", 8);
        juridique.put("jugement", 8);
        DICTIONNAIRE.put("Document Juridique", juridique);

        // ══════════════════════════════════════
        // ✉️ CORRESPONDANCE OFFICIELLE
        // ══════════════════════════════════════
        Map<String, Integer> correspondance = new HashMap<>();
        correspondance.put("courrier", 10);
        correspondance.put("lettre officielle", 10);
        correspondance.put("ministere", 8);
        correspondance.put("administration", 6);
        correspondance.put("cordialement", 5);
        correspondance.put("salutations", 5);
        correspondance.put("reference", 3);
        correspondance.put("objet", 4);
        correspondance.put("expediteur", 5);
        correspondance.put("destinataire", 5);
        DICTIONNAIRE.put("Correspondance Officielle", correspondance);
    }

    /**
     * 🎯 MÉTHODE PRINCIPALE
     */
    public ClassificationResultDto classifier(String titre, String description) {

        String texteComplet = (titre != null ? titre : "") + " " + (description != null ? description : "");
        String texteNormalise = normaliserTexte(texteComplet);

        Map<String, Integer> scores = new HashMap<>();
        Map<String, List<String>> motsCleTrouves = new HashMap<>();

        for (Map.Entry<String, Map<String, Integer>> entry : DICTIONNAIRE.entrySet()) {
            String typeName = entry.getKey();
            Map<String, Integer> motsCles = entry.getValue();

            int scoreType = 0;
            List<String> motsDetectes = new ArrayList<>();

            for (Map.Entry<String, Integer> motCle : motsCles.entrySet()) {
                String mot = motCle.getKey();
                int poids = motCle.getValue();

                if (texteNormalise.contains(mot)) {
                    scoreType += poids;
                    motsDetectes.add(mot);
                }
            }

            scores.put(typeName, scoreType);
            motsCleTrouves.put(typeName, motsDetectes);
        }

        String meilleurType = "Autre";
        int meilleurScore = 0;

        for (Map.Entry<String, Integer> entry : scores.entrySet()) {
            if (entry.getValue() > meilleurScore) {
                meilleurScore = entry.getValue();
                meilleurType = entry.getKey();
            }
        }

        int scoreMaximal = calculerScoreMaximal(meilleurType);
        int confiance = 0;
        if (scoreMaximal > 0) {
            confiance = Math.min(100, (meilleurScore * 100) / scoreMaximal);
        }

        ClassificationResultDto resultat = new ClassificationResultDto();
        resultat.setTypeSuggere(meilleurType);
        resultat.setLibelleLisible(meilleurType);
        resultat.setConfiance(confiance);
        resultat.setScore(meilleurScore);
        resultat.setMotsClesDetectes(motsCleTrouves.get(meilleurType));
        resultat.setMessage(genererMessage(confiance, meilleurType));

        Long typeArchiveId = trouverTypeArchiveId(meilleurType);
        resultat.setTypeArchiveId(typeArchiveId);

        return resultat;
    }

    private String normaliserTexte(String texte) {
        if (texte == null) return "";

        String result = texte.toLowerCase();
        result = Normalizer.normalize(result, Normalizer.Form.NFD);
        result = result.replaceAll("\\p{InCombiningDiacriticalMarks}+", "");
        result = result.replaceAll("[^a-z0-9\\s]", " ");
        result = result.replaceAll("\\s+", " ").trim();

        return result;
    }

    private int calculerScoreMaximal(String type) {
        Map<String, Integer> motsCles = DICTIONNAIRE.get(type);
        if (motsCles == null) return 0;

        int total = 0;
        for (Integer poids : motsCles.values()) {
            total += poids;
        }
        return total / 2;
    }

    private String genererMessage(int confiance, String type) {
        if (confiance >= 80) {
            return "🎯 L'IA est très confiante : ce document est un(e) " + type;
        } else if (confiance >= 50) {
            return "🤔 L'IA suggère : " + type + " (à vérifier)";
        } else if (confiance >= 20) {
            return "❓ Suggestion peu fiable : " + type;
        } else {
            return "⚠️ Aucun mot-clé identifié, veuillez choisir manuellement";
        }
    }

    private Long trouverTypeArchiveId(String libelleType) {
        List<TypeArchive> tousTypes = typeArchiveRepository.findAll();

        for (TypeArchive type : tousTypes) {
            if (type.getLibelle() != null &&
                    type.getLibelle().equalsIgnoreCase(libelleType)) {
                return type.getId();
            }
        }

        for (TypeArchive type : tousTypes) {
            if (type.getLibelle() != null &&
                    type.getLibelle().toLowerCase().contains(libelleType.toLowerCase())) {
                return type.getId();
            }
        }

        return null;
    }
}