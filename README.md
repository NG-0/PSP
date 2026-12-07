# AI-PERT Estimacijos Sistema

Daugiaklientė (multi-tenant) programinės įrangos projektų sąmatų skaičiavimo sistema, taikanti modifikuotą PERT metodiką su dirbtinio intelekto (DI) greitinimo (S) ir rizikos (R) koeficientais.

## 1. Paleidimas konteineriuose

```bash
docker compose up --build -d
```

Sustabdymui:

```bash
docker compose down
```

## 2. Konfigūracija per aplinkos kintamuosius

Sistema nuskaito nustatymus iš aplinkos kintamųjų (`AppConfig.fromEnv()`), todėl konfigūraciją galima keisti be kodo modifikacijų (žr. `.env.example`):

| Kintamasis | Aprašymas | Numatytoji reikšmė |
| :--- | :--- | :--- |
| `SERVER_PORT` | HTTP API serverio portas | `8080` |
| `DEFAULT_STANDARD_BUFFER` | Numatytasis standartinės kainos buferio daugiklis (+15 %) | `1.15` |
| `DEFAULT_SAFE_BUFFER` | Numatytasis saugios kainos buferio daugiklis (+30 %) | `1.30` |

## 3. Rolės, teisių tikrinimas ir duomenų izoliacija

Kiekviena API užklausa apdorojama **be būsenos išlaikymo serverio procese (*stateless*)** — naudotojo kontekstas perduodamas per HTTP antraštes (`X-User-Id`, `X-Tenant-Id`, `X-Role`):

* **`TENANT_VIEWER`**: gali **skaityti** (`GET`) tik savo kliento (`X-Tenant-Id == targetTenantId`) sąmatą, užduotis ir konfigūraciją. Bandymas keisti nustatymus arba pasiekti kito kliento duomenis grąžina `403 Forbidden`.
* **`TENANT_ADMIN`**: gali **skaityti ir keisti** (`GET`, `PUT`) tik savo kliento buferius ir projektus. Pakeitus vieno kliento buferius (pvz., `AgenturaAlpha`), pasikeičia tik to kliento sąmatos skaičiavimai, o kiti klientai (pvz., `FreelancerBeta`) išlieka nepaliesti.

### API patikra (`curl`)

1. **Skaitymas (`TENANT_VIEWER` savo kliento):**
```bash
curl.exe -i -H "X-User-Id: u1" -H "X-Tenant-Id: AgenturaAlpha" -H "X-Role: TENANT_VIEWER" http://localhost:8080/api/tenants/AgenturaAlpha/estimate
```

2. **Bandymas keisti su `TENANT_VIEWER` (grąžina `403 Forbidden`):**
```bash
curl.exe -i -X PUT -H "X-User-Id: u1" -H "X-Tenant-Id: AgenturaAlpha" -H "X-Role: TENANT_VIEWER" `
  "http://localhost:8080/api/tenants/AgenturaAlpha/config?standard=1.25&safe=1.45"
```

3. **Keitimas su `TENANT_ADMIN` tik `AgenturaAlpha` (grąžina `200 OK`):**
```bash
curl.exe -i -X PUT -H "X-User-Id: admin1" -H "X-Tenant-Id: AgenturaAlpha" -H "X-Role: TENANT_ADMIN" `
  "http://localhost:8080/api/tenants/AgenturaAlpha/config?standard=1.25&safe=1.45"
```

4. **Bandymas skaityti kito kliento (`FreelancerBeta`) duomenis (grąžina `403 Forbidden`):**
```bash
curl.exe -i -H "X-User-Id: admin1" -H "X-Tenant-Id: AgenturaAlpha" -H "X-Role: TENANT_ADMIN" `
  http://localhost:8080/api/tenants/FreelancerBeta/estimate
```

## 4. Automatinis testavimas

Visų JUnit 5 testų paleidimas:

```bash
mvn test
```

### Pagrindiniai tikrinami scenarijai (`AiPertCalculationEngineTest`)
* **Standartinis skaičiavimas (`testNormalCase`):** patikrina PERT trukmę ($E$), standartinį nuokrypį ($\sigma$) ir tris kainų lygius (agresyvi, standartinė, saugi).
* **Padidintos rizikos atvejis (`testEdgeCaseHighRiskLogic`):** patikrina perspėjimų generavimą sudėtingos logikos užduotims su aukštu DI lygiu.
* **Įvesties validacija (`testInvalidTimeEstimatesException`):** užtikrina, kad nekorektiški laiko įverčiai ($M < O$ arba $P < M$) būtų atmesti.
* **Plečiamumas (`testAgenticAiLevelEstimate`):** patikrina naujo `AGENTIC` DI lygio ($S = 0.10, R = 1.50$) veikimą nekeičiant skaičiavimo variklio.
* **RBAC ir duomenų izoliacija (`testTenantDataIsolationAndRbac`, `testSingleTenantConfigChangeIsolatesBehavior`):** įrodo, kad skirtingų klientų duomenys yra izoliuoti, teisės tikrinamos pagal rolę, o vieno kliento konfigūracijos pakeitimas neveikia kitų klientų.