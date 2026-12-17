package runner;

import org.junit.runner.RunWith;

import io.cucumber.junit.Cucumber;
import io.cucumber.junit.CucumberOptions;

@RunWith(Cucumber.class)
@CucumberOptions(
    features = "src/test/resources",
    glue = "steps",
    //tags = "@cp01"
    plugin = {"pretty",
              "html:build/cucumber-reports",
              "json:build/reports/cucumber/reporte.json"}
)
public class TestRunner {
}