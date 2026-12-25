# The ClusterFuzzLite build of the Jazzer fuzz targets in fuzz/; see
# docs/operations/ci.md. The base image brings Jazzer and a JDK.
FROM gcr.io/oss-fuzz-base/base-builder-jvm:v1@sha256:8fb0c1b36d82a30c3449ad0cb5852dfa25b2953b1d74b73bc4956e5879ef727a
COPY . $SRC/keginker
WORKDIR $SRC/keginker
COPY .clusterfuzzlite/build.sh $SRC/
