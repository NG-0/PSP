# „Freelance“ Projekto Laiko ir Kainos Skaičiuoklė (AI-PERT Prototipas)

Išmanioji projekto sąmatų skaičiuoklė, įvertinanti projekto trukmę, statistinį standartinį nuokrypį ($\sigma$) ir trijų lygmenų kainodarą, atsižvelgiant į DI įrankių naudojimo lygį bei klaidų taisymo rizikas.

## Reikalingi įrankiai ir versijos
* **Java:** JDK 17+
* **Maven:** 3.8+
* **Testavimo karkasas:** JUnit 5.10.2

## Projekto struktūra
* `Model.java` – duomenų modeliai (`Task`, `EstimationResult`, enum'ai) ir verslo išimtys (`InvalidTimeEstimatesException`, `UnauthorizedTenantAccessException`).
* `CoefficientConfig.java` – empirinių DI greitinimo ($S$) ir rizikos ($R$) koeficientų konfigūracija visoms 9 tipų/DI lygių kombinacijoms.
* `AiPertCalculationEngine.java` – pagrindinis skaičiavimo variklis (validacija, modifikuota PERT formulė, standartinis nuokrypis, kainų rėžiai, rizikos įspėjimai).
* `TenantProjectRepository.java` – kelių klientų (*multitenancy*) duomenų saugykla su prieigos kontrole (užduotims ir tarifams).
* `Main.java` – konsolinė prototipo demonstracija su pavyzdiniais duomenimis.
* `AiPertCalculationEngineTest.java` – automatiniai JUnit testai.

## Konfigūracija ir prielaidos
Papildomų API raktų ar išorinių duomenų bazių šiam prototipui nereikia. Koeficientai ($S$ ir $R$) bei kainų buferiai (+15 % standartinis, +30 % saugus) yra apibrėžti kaip projekto prielaidos `CoefficientConfig` ir `AiPertCalculationEngine` klasėse.

## Paleidimas ir testavimas
   ```bash
   mvn clean test