# AMBIT 

[AMBIT](http://ambit.sourceforge.net/) offers chemoinformatics functionality via OpenTox API compliant REST web services.

* Chemical structures, substances, nanomaterials and data storage in MySQL database;

* Substructure, similarity and other queries ([The CDK](https://cdk.github.io/); [AMBIT SMARTS](http://ambit.sourceforge.net/smarts.html), [SMIRKS](http://ambit.sourceforge.net/smirks.html), tautomers);

* Descriptor calculation and predictive models building (Weka, [Toxtree](http://toxtree.sourceforge.net/)).

# Applications

- [The LRI AMBIT Read across tool](https://ambitlri.ideaconsult.net/) loaded with REACH dossiers

- [Nanomaterials databases](http://search.data.enanomapper.net), [download at](http://ambit.sourceforge.net/enanomapper)

- [structure standardization, tautomers](https://zenodo.org/record/1145812)

- applicability domain [Ambit Discovery](http://ambit.sourceforge.net/download_ambitdiscovery.html) and [more recent command line application](https://github.com/ideaconsult/appdomain)

- More applications using AMBIT and examples how to call AMBIT modules at https://github.com/ideaconsult/apps-ambit

## CI and snapshots

Pull requests run Maven verification without Nexus credentials. After an upstream
snapshot changes, use **Actions → Maven CI → Run workflow** on the desired branch
to rebuild against Nexus. Leave **Publish snapshots** unchecked for verification.

| Branch | Version | Builds |
| --- | --- | --- |
| `master` | `4.1.0-SNAPSHOT` | Libraries and applications |
| `restlet-free-reporters` | `4.3.0-SNAPSHOT` | Libraries for AMBIT Quarkus |
| `modbcum_update` | `4.2.0-SNAPSHOT` | Libraries and applications, manual publication only |

Use JDK 17 and a disposable MariaDB 10.11 instance on localhost port 3306.
The tests **drop and recreate tables** in `ambit-test`. Give the test account
`guest` (password `guest`) full privileges on that database only. Start with
an empty database and use Maven settings without service profiles or credentials.

```sh
mvn -U -f ambit2-all/pom.xml clean buildnumber:create install -DskipTests=false
# Only on master and modbcum_update, using the same local Maven repository
mvn -f ambit2-apps/pom.xml clean buildnumber:create verify -Pconfig_override -DskipTests=true
```

The library build runs the configured test suites. The application build
packages the WAR and supporting artifacts without running application tests.

### Publishing

An administrator must first restrict the `nexus-snapshots` environment to the
branches above and set its `NEXUS_USERNAME` and `NEXUS_PASSWORD` secrets for
snapshot uploads only. The repository variable `NEXUS_PUBLISH` controls publication.

- Unset or `disabled` permits verification only.
- `manual` enables publication through **Run workflow** with **Publish snapshots** checked.
- `automatic` also publishes successful pushes to `master` and `restlet-free-reporters`.

Publication rebuilds the verified commit on a fresh runner and skips test execution
while retaining test JARs. It rejects superseded revisions. Maven uploads can fail
partway through, so inspect Nexus before retrying. Keep only one CI publisher
active for each snapshot version.
