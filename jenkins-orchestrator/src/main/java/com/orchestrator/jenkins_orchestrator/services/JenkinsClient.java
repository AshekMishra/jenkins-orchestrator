package com.orchestrator.jenkins_orchestrator.services;

import com.orchestrator.jenkins_orchestrator.entities.Build;
import lombok.RequiredArgsConstructor;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;
import org.springframework.http.*;

@Service
@RequiredArgsConstructor
public class JenkinsClient {

    private final RestTemplate restTemplate = new RestTemplate();
    private final Environment env;


    public String triggerBuild(Build build) {

        String url = jenkinsBaseUrl()
                + "job/" + build.getService()
                + "/buildWithParameters";

        HttpEntity<?> request = authenticatedEntityWithCrumb(null);

        ResponseEntity<String> response =
                restTemplate.postForEntity(url, request, String.class);

        return response.getHeaders().getFirst("Location");
    }

    public Integer waitForBuildNumber(String queueUrl) throws InterruptedException {

        while (true) {
            ResponseEntity<Map> response =
                    restTemplate.exchange(
                            queueUrl + "api/json",
                            HttpMethod.GET,
                            authenticatedEntity(),
                            Map.class
                    );

            Map body = response.getBody();
            if (body != null && body.get("executable") != null) {
                Map exec = (Map) body.get("executable");
                return (Integer) exec.get("number");
            }

            Thread.sleep(2000);
        }
    }

    public String getBuildResult(String job, int buildNumber) {

        String url = jenkinsBaseUrl()
                + "job/" + job + "/" + buildNumber + "/api/json";

        ResponseEntity<Map> response =
                restTemplate.exchange(
                        url,
                        HttpMethod.GET,
                        authenticatedEntity(),
                        Map.class
                );

        return (String) response.getBody().get("result");
    }

    public void triggerRollbackBuild(Build lastGoodBuild) {

        String url = jenkinsBaseUrl()
                + "job/" + lastGoodBuild.getService()
                + "/buildWithParameters"
                + "?ROLLBACK=true"
                + "&ROLLBACK_BUILD_NUMBER=" + lastGoodBuild.getJenkinsBuildNumber();

        HttpEntity<?> request = authenticatedEntityWithCrumb(null);
        restTemplate.postForEntity(url, request, String.class);
    }

    public String getGitCommit(String job, int buildNumber) {

        String url = jenkinsBaseUrl()
                + "job/" + job + "/" + buildNumber + "/api/json";

        ResponseEntity<Map> response =
                restTemplate.exchange(
                        url,
                        HttpMethod.GET,
                        authenticatedEntity(),
                        Map.class
                );

        List<Map> actions = (List<Map>) response.getBody().get("actions");
        for (Map action : actions) {
            if (action.containsKey("lastBuiltRevision")) {
                Map rev = (Map) action.get("lastBuiltRevision");
                return (String) rev.get("SHA1");
            }
        }
        return null;
    }

    public String getArtifactVersion(String job, int buildNumber) {

        String url = jenkinsBaseUrl()
                + "job/" + job + "/" + buildNumber + "/api/json";

        ResponseEntity<Map> response =
                restTemplate.exchange(
                        url,
                        HttpMethod.GET,
                        authenticatedEntity(),
                        Map.class
                );

        List<Map> artifacts = (List<Map>) response.getBody().get("artifacts");
        if (artifacts != null && !artifacts.isEmpty()) {
            return artifacts.get(0).get("fileName").toString();
        }
        return null;
    }

    private HttpEntity<?> authenticatedEntity() {
        HttpHeaders headers = new HttpHeaders();
        headers.setBasicAuth(jenkinsUser(), jenkinsToken());
        return new HttpEntity<>(headers);
    }

    private HttpEntity<?> authenticatedEntityWithCrumb(Object body) {

        Crumb crumb = fetchCrumb();

        HttpHeaders headers = new HttpHeaders();
        headers.setBasicAuth(jenkinsUser(), jenkinsToken());
        headers.add(crumb.field, crumb.value);
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

        return new HttpEntity<>(body, headers);
    }

    private Crumb fetchCrumb() {

        HttpHeaders headers = new HttpHeaders();
        headers.setBasicAuth(jenkinsUser(), jenkinsToken());

        ResponseEntity<Map> response =
                restTemplate.exchange(
                        jenkinsBaseUrl() + "crumbIssuer/api/json",
                        HttpMethod.GET,
                        new HttpEntity<>(headers),
                        Map.class
                );

        Map body = response.getBody();
        return new Crumb(
                (String) body.get("crumbRequestField"),
                (String) body.get("crumb")
        );
    }

    private String jenkinsBaseUrl() {
        return env.getProperty("jenkins.base.url");
    }

    private String jenkinsToken() {
        return env.getProperty("jenkins.key");
    }

    private String jenkinsUser() {
        return "admin";
    }

    private record Crumb(String field, String value) {}
}
