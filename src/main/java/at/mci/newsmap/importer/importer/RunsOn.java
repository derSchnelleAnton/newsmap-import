package at.mci.newsmap.importer.importer;

@FunctionalInterface
public interface RunsOn<T> {

    public void run(T item);

}
