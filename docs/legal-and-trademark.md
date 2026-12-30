# Rechtlicher Leitfaden & Marken-Compliance (Legal & Trademark Guidelines)

## 1. Markenrechtliche Situation (Vaadin Ltd. Trademark Policy)
* **Geschützte Marken:** Der Name **„Vaadin“** sowie das Vaadin-Logo (inklusive des `}>`-Symbols) sind eingetragene Warenzeichen der *Vaadin Ltd.*
* **Nutzungsbeschränkung:** Ohne ausdrückliche schriftliche Genehmigung der Vaadin Ltd. darf der Name „Vaadin“ nicht als führender Produktname oder Markenbestandteil verwendet werden, wenn dadurch der Eindruck einer offiziellen Zugehörigkeit, Zertifizierung oder Billigung erweckt werden könnte.
* **Erlaubte Benennung (Nominative Fair Use):**
  * ✅ **Erlaubt:** *„Free Components Kit for Vaadin“*, *„Open Source Component Library compatible with Vaadin Flow“*
  * ⚠️ **Riskant / Abmahngefährdet:** *„Vaadin Pro Free“*, *„Vaadin Official Pro Alternative“*

## 2. Pflicht-Disclaimer in Dokumentation & Distribution
In allen Veröffentlichungen (README, Web-Dokumentation, Maven POM, Directory-Eintrag) muss zwingend folgender Disclaimer platziert werden:

> **Trademark & Legal Disclaimer:**  
> *Vaadin is a registered trademark of Vaadin Ltd. This project is an independent open-source library and reference kit and is NOT affiliated with, endorsed by, or sponsored by Vaadin Ltd.*

## 3. Lizenzierung & Veröffentlichungsmodell (Dual Distribution)
Das Projekt verfolgt eine zweigleisige Bereitstellungsstrategie:

1. **Maven Core Library (`.jar`):**
   * Veröffentlichung unter der **Apache 2.0 Lizenz** (kompatibel mit Vaadin Core).
   * Ermöglicht Unternehmen den rechtssicheren Einsatz in Closed-Source- & Enterprise-Projekten ohne Copyleft-Risiko.
2. **Showcase & Reference Application (Repository):**
   * Bereitstellung als Open-Source Referenz-Architektur / Template-Repository.
   * Frei forkbar für Entwickler als Ausgangsbasis.
