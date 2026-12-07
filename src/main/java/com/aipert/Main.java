package com.aipert;

import java.io.IOException;

public class Main {
    public static void main(String[] args) throws IOException {
        AppConfig appConfig = AppConfig.fromEnv();
        TenantConfig defaultConfig = new TenantConfig(appConfig.defaultStandardBuffer(), appConfig.defaultSafeBuffer());

        CoefficientProvider provider = new CoefficientConfig();
        AiPertCalculationEngine engine = new AiPertCalculationEngine(provider);
        TenantProjectRepository repository = new TenantProjectRepository(new TenantAccessGuard(), defaultConfig);

        ApiServer server = new ApiServer(appConfig, engine, repository);
        server.start();

        System.out.println("AI-PERT API serveris paleistas ant port: " + appConfig.serverPort());
    }
}