package at.mci.newsmap.importer.transformer;

import java.util.LinkedList;
import java.util.Queue;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import at.mci.newsmap.importer.ArticleWrapper;
import at.mci.newsmap.importer.transformer.steps.CleanerStep;
import at.mci.newsmap.importer.transformer.steps.ExtractorStep;
import at.mci.newsmap.importer.transformer.steps.SlimGeocoderStep;

@Component
public class StepAssembler {
    private CleanerStep cleanerStep;
    private ExtractorStep transformerStep;
    private SlimGeocoderStep slimGeocoderStep;

    @Autowired
    public StepAssembler(
        CleanerStep cleanerStep,
        ExtractorStep transformerStep,
        SlimGeocoderStep slimGeocoderStep
    ) {
        this.cleanerStep = cleanerStep;
        this.transformerStep = transformerStep;
        this.slimGeocoderStep = slimGeocoderStep;
    }

    // Use this method to define rules which steps to enrich the wrapper with once there are multiple importer strategies
    public Queue<Transforms<ArticleWrapper>> getTransformations(ArticleWrapper wrapper) {
        Queue<Transforms<ArticleWrapper>> steps = new LinkedList<>();
        steps.add(cleanerStep);
        steps.add(transformerStep);
        steps.add(slimGeocoderStep);
        return steps;
    }

}
