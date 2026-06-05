package features.insurancepolicy.exposition;

import org.junit.platform.suite.api.ConfigurationParameter;
import org.junit.platform.suite.api.SelectClasspathResource;
import org.junit.platform.suite.api.Suite;

import static io.cucumber.junit.platform.engine.Constants.FILTER_TAGS_PROPERTY_NAME;
import static io.cucumber.junit.platform.engine.Constants.GLUE_PROPERTY_NAME;
import static io.cucumber.junit.platform.engine.Constants.PLUGIN_PROPERTY_NAME;

@Suite
@SelectClasspathResource("features")
@ConfigurationParameter(key = PLUGIN_PROPERTY_NAME, value = "json:build/cucumber/exposition.json, html:build/cucumber/exposition.html, pretty")
@ConfigurationParameter(key = GLUE_PROPERTY_NAME, value = "features.insurancepolicy.exposition")
@ConfigurationParameter(key = FILTER_TAGS_PROPERTY_NAME, value = "not @frontend-only and not @wip")
public class ExpositionCucumberTest {
}
