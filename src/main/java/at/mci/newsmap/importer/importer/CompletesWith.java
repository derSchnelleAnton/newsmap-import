package at.mci.newsmap.importer.importer;

@FunctionalInterface
public interface CompletesWith<T> {

    public void onComplete(T item);

}
