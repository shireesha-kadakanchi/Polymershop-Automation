Selenium Automation Framework for Polymer Shop E-commerce Site

# Overview
This repository contains a comprehensive Selenium automation framework built using the Page Object Model design pattern with TestNG for testing the Polymer Shop E-commerce website. The framework is designed to be robust, scalable, and maintainable, with support for data-driven testing, cross-browser testing, and detailed reporting.

# Features
Page Object Model Design Pattern: Enhances test maintenance and reduces code duplication
Data-Driven Testing: Using Excel, CSV, and JSON data sources
Cross-Browser Testing: Support for Chrome, Firefox, Edge, and Safari
Parallel Test Execution: Utilizing TestNG's parallel execution capabilities
Comprehensive Reporting: Integration with ExtentReports for detailed test reports
Screenshot Capture: Automatic capture on test failure
Logging: Detailed logging using Log4j
Configuration Management: Externalized configuration using properties files
Retry Mechanism: Automatic retry for flaky tests
CI/CD Integration: Ready for integration with Jenkins, GitHub Actions, etc.
Dockerized Execution: Support for running tests in Docker containers

# Prerequisites
Java JDK 17 
Maven 
Browsers: Chrome, Firefox
WebDrivers for respective browsers
Eclipse

# Setup and Installation
Clone the repository:
git clone https://github.com/yourusername/selenium-polymer-shop-framework.git
cd selenium-polymer-shop-framework

# Install dependencies:
mvn clean install -DskipTests

# WebDriver Setup:
The framework uses WebDriverManager to automatically download and configure the appropriate WebDriver binaries. No manual setup is required.
# Configure environment:
Update the src/main/resources/config/config.properties file with your environment-specific settings.
# Configuration
The framework can be configured using the config.properties file:

# Test Execution
Running Tests with Maven
Run all tests:
mvn clean test

# Running Tests from IDE
Right-click on the testng.xml file
Select "Run As" > "TestNG Suite"
# Test Coverage
--The framework includes 25+ test cases covering the following areas:
1:- Home Page Tests
Verify page title and header
Validate navigation menu items
Test search functionality
Verify featured products display
Test category navigation
2:- Product Listing Tests
Verify product list display
Test product filtering
Validate sorting functionality
Test pagination
3:- Product Details Tests
Verify product details display
Test product image gallery
Validate product specifications
Test product variants selection
Verify "Add to Cart" functionality
Test product reviews display
4:- Cart Tests
Verify adding products to cart
Test updating product quantity
Validate removing products from cart
Test cart summary calculation
Verify "Continue Shopping" functionality
Test "Proceed to Checkout" functionality
5:- Checkout Process Tests
Verify checkout form display
Test form validation
Validate shipping options
Test payment methods
Verify order summary
Test order placement
# Reporting
The framework generates detailed HTML reports using ExtentReports after each test execution. Reports include:
Test status (Pass/Fail/Skip)
Execution time
Test steps with timestamps
Screenshots for failed tests
# Environment details
Browser information
Reports are generated in the target/reports/ directory.
Sample Report
# Coding Standards
Follow Java coding conventions
Write unit tests for utilities
Update documentation as needed
Ensure all tests pass before submitting a pull request
# Troubleshooting
--Common Issues
~Tests fail with ElementNotInteractableException
Increase the wait time in config.properties
Check if elements are visible before interaction
~WebDriver initialization fails
Ensure you have stable internet connection for WebDriverManager
Try specifying the driver path manually in config.properties
~Data-driven tests fail
Verify the test data files exist in the correct location
Check the data format matches what the tests expect
