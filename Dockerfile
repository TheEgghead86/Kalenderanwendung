FROM ubuntu:latest
# TODO -> Ist dann später wichtig fuer die Ennrichtung von GitHub Actions
LABEL authors="nickschaefer"

ENTRYPOINT ["top", "-b"]