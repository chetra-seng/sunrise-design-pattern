package adapters;

/**
 * VIEW — the Humble Object. It is hard to test (it touches the console), so it
 * is kept so simple that there is nothing in it worth testing.
 */
public class ConsoleView {
    public void render(LoanViewModel viewModel) {
        System.out.println(viewModel.headline);
        System.out.println(viewModel.detail);
        System.out.println();
    }
}
