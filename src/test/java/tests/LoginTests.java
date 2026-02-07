package tests;

import base.BaseTest;
import listeners.TestListener;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;
import pages.DashboardPage;
import pages.LoginPage;
import utils.ExcelUtil;
import utils.ExtentTestManager;
import utils.ScreenshotUtil;


@Listeners(TestListener.class)
public class LoginTests extends BaseTest {

    @DataProvider(name = "loginData")
    public Object[][] loginData() {
        return ExcelUtil.readSheet("login-data.xlsx", "LoginTests")
                .stream()
                .map(o -> (Object[]) o)
                .toArray(Object[][]::new);
    }

    /**
     * Data-driven login test using Excel.
     * Columns: testCaseId, username, password, expectedResult (SUCCESS/ERROR), expectedError
     */
    @Test(dataProvider = "loginData")
    public void loginDDT(String testCaseId,
                         String username,
                         String password,
                         String expectedResult,
                         String expectedError) {

        ExtentTestManager.getTest().info("Executing " + testCaseId +
                " with user='" + username + "', expectedResult=" + expectedResult);

        LoginPage login = new LoginPage(driver);
        login.open();

        login.login(username, password);
        ScreenshotUtil.capture(driver, testCaseId);

        if ("SUCCESS".equalsIgnoreCase(expectedResult)) {
            DashboardPage dashboard = new DashboardPage(driver);
            boolean actual = dashboard.isDisplayed();
            ExtentTestManager.getTest().info("Asserting successful login for " + testCaseId);
            Assert.assertTrue(actual, "Dashboard should be visible after login");
            ExtentTestManager.getTest().pass(testCaseId + " PASSED");
        } else if ("ERROR".equalsIgnoreCase(expectedResult)) {
            boolean errorShown = login.isErrorDisplayed();
            ExtentTestManager.getTest().info("Asserting error for " + testCaseId +
                    " expectedError=" + expectedError);
            Assert.assertTrue(errorShown, "Error message should be displayed for invalid login");
            ExtentTestManager.getTest().pass(testCaseId + " PASSED");
        } else {
            Assert.fail("Unknown expectedResult value in Excel for " + testCaseId + ": " + expectedResult);
        }
    }
}
