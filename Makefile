JUNIT=../junit5.jar
CP=.:$(JUNIT)

# compile all java files
classes:
	javac -cp $(CP) *.java

startServer: classes
	java -cp $(CP) WebApp 8000

runAllTests: classes
	java -jar $(JUNIT) --class-path . --select-class BackendTests

clean:
	rm -f *.class
