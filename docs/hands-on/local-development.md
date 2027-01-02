# Run the café locally

Before the session, install JDK 25, Maven 3.9+, Bash, zip and Python 3.10+. From the repository root, build and start Spring Boot 4.2.1 on localhost port 8080. Leave CAFE_TABLE unset locally.

```bash
unset CAFE_TABLE
./package.sh
java -cp 'sources/coffeeshop/kata/target/*:sources/coffeeshop/kata/target/dependency/*' bcn.Cafe 2
# Last line should be 5.00. Now start the server.
java -cp 'sources/coffeeshop/kata/target/*:sources/coffeeshop/kata/target/dependency/*' bcn.Cafe
```

Open [the café counter](http://127.0.0.1:8080/) in your browser. Refill beans and milk, place a ticket and mark each cup ready. For a scripted run, in another terminal run `python3 exercise.py`. The client stocks the café if needed, submits the same order twice and checks that it reserves only two portions. With one drink ready it expects HTTP 409 on delivery. With both ready it expects DELIVERED and €5.00. Stop the server with Ctrl+C. Local storage resets on exit and preparation starts synchronously.

For the optional persistence integration test, start DynamoDB Local on 127.0.0.1 port 8000, then run `TEST_DYNAMO_LOCAL=true ./package.sh`. The test uses dummy credentials and a disposable test table.

If Maven reports an invalid release, check the Java home in `mvn -version`. If port 8080 is busy, stop the other server before starting this one. A missing dependency directory means the build did not complete.

Try the [manual requests](api-examples.md) on a fresh process, then [compare storage options](integration-testing.md). [Back to the guides](../README.md).
