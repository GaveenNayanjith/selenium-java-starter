package io.qastarter.tests;

import io.qastarter.data.Users;
import io.qastarter.driver.DriverManager;
import io.qastarter.pages.InventoryPage;
import io.qastarter.pages.LoginPage;
import io.qastarter.reporting.AllureEnvironment;
import io.qastarter.reporting.Evidence;
import org.openqa.selenium.WebDriver;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.BeforeSuite;

/**
 * Test lifecycle: one fresh browser per test method, evidence on failure, guaranteed cleanup.
 *
 * <p>A fresh browser per test costs a second or two but removes cross-test state leaks
 * (cookies, local storage, cart contents), which is the most common source of order-dependent
 * flaky tests.
 */
public abstract class BaseTest {

    @BeforeSuite(alwaysRun = true)
    public void describeEnvironment() {
        AllureEnvironment.write();
    }

    @BeforeMethod(alwaysRun = true)
    public void startBrowser() {
        DriverManager.start();
    }

    /**
     * Screenshot is taken here rather than in a TestNG listener so it is guaranteed to run
     * before the browser is closed.
     */
    @AfterMethod(alwaysRun = true)
    public void stopBrowser(ITestResult result) {
        try {
            if (result.getStatus() == ITestResult.FAILURE && DriverManager.isRunning()) {
                Evidence.captureFailure(DriverManager.get(),
                        result.getTestClass().getRealClass().getSimpleName() + "." + result.getMethod().getMethodName());
            }
        } finally {
            DriverManager.quit();
        }
    }

    protected WebDriver driver() {
        return DriverManager.get();
    }

    protected LoginPage openLogin() {
        return new LoginPage(driver()).open();
    }

    protected InventoryPage loginAsStandardUser() {
        return openLogin().loginAs(Users.standard(), Users.password());
    }
}
