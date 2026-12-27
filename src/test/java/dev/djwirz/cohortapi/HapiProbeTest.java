package dev.djwirz.cohortapi;

import static org.assertj.core.api.Assertions.assertThat;

import ca.uhn.fhir.context.FhirContext;
import ca.uhn.fhir.rest.annotation.IdParam;
import ca.uhn.fhir.rest.annotation.Read;
import ca.uhn.fhir.rest.server.IResourceProvider;
import ca.uhn.fhir.rest.server.RestfulServer;
import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;
import org.hl7.fhir.instance.model.api.IBaseResource;
import org.hl7.fhir.r4.model.Patient;
import org.hl7.fhir.r4.model.IdType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.web.servlet.ServletRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

/** J1-2 probe (ADR 0003): does HAPI 9.0.1's plain RestfulServer run inside Spring Boot 4.0.x? */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("h2")
@Import(HapiProbeTest.Config.class)
class HapiProbeTest {

    static final FhirContext FHIR = FhirContext.forR4();

    @TestConfiguration
    static class Config {
        @Bean
        ServletRegistrationBean<RestfulServer> fhirServlet() {
            RestfulServer server = new RestfulServer(FHIR);
            server.setResourceProviders(List.<IResourceProvider>of(new FixturePatientProvider()));
            ServletRegistrationBean<RestfulServer> bean = new ServletRegistrationBean<>(server, "/fhir/*");
            bean.setName("fhir");
            bean.setLoadOnStartup(1);
            return bean;
        }
    }

    static class FixturePatientProvider implements IResourceProvider {
        @Override
        public Class<? extends IBaseResource> getResourceType() {
            return Patient.class;
        }

        @Read
        public Patient read(@IdParam IdType id) throws Exception {
            try (InputStream in = getClass().getResourceAsStream("/fixture-patient.json")) {
                Patient p = FHIR.newJsonParser().parseResource(Patient.class, in);
                if (!p.getIdElement().getIdPart().equals(id.getIdPart())) {
                    throw new ca.uhn.fhir.rest.server.exceptions.ResourceNotFoundException(id);
                }
                return p;
            }
        }
    }

    @Value("${local.server.port}")
    int port;

    HttpResponse<String> get(String path) throws Exception {
        return get(path, "application/fhir+json");
    }

    HttpResponse<String> get(String path, String accept) throws Exception {
        return HttpClient.newHttpClient().send(
                HttpRequest.newBuilder(URI.create("http://localhost:" + port + path))
                        .header("Accept", accept).build(),
                HttpResponse.BodyHandlers.ofString());
    }

    @Test
    void capabilityStatement() throws Exception {
        HttpResponse<String> r = get("/fhir/metadata");
        assertThat(r.statusCode()).isEqualTo(200);
        assertThat(r.body()).contains("\"resourceType\":\"CapabilityStatement\"").contains("\"fhirVersion\":\"4.0.1\"");
    }

    @Test
    void readFixturePatient() throws Exception {
        HttpResponse<String> r = get("/fhir/Patient/fixture-1");
        assertThat(r.statusCode()).isEqualTo(200);
        assertThat(r.body()).contains("\"family\":\"Testcase\"");
        assertThat(get("/fhir/Patient/nope").statusCode()).isEqualTo(404);
    }

    @Test
    void healthStillWorksNextToHapi() throws Exception {
        assertThat(get("/actuator/health", "application/json").body()).contains("UP");
    }
}
