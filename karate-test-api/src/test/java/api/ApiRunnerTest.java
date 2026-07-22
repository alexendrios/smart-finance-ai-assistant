package api;

import com.intuit.karate.junit5.Karate;

/**
 * Runner unico da suite. O QA so precisa rodar:
 *
 *   mvn test                    (ambiente local)
 *   mvn test -Dkarate.env=hml   (homologacao)
 *   mvn test -Dkarate.env=prod  (smoke em producao)
 *
 * Nenhuma classe deste projeto conhece Controller, Service ou Repository
 * da Smart Finance API: tudo aqui e HTTP puro via Karate.
 */
class ApiRunnerTest {

    @Karate.Test
    Karate testAll() {
        // roda todas as .feature dentro de resources/features
        return Karate.run("classpath:features");
    }

    @Karate.Test
    Karate testSmoke() {
        // usado em producao: so cenarios marcados com @smoke
        return Karate.run("classpath:features").tags("@smoke");
    }
}
