#!/bin/sh
# ----------------------------------------------------------------------------
# Licensed to the Apache Software Foundation (ASF) under one
# or more contributor license agreements.  See the NOTICE file
# distributed with this work for additional information
# regarding copyright ownership.  The ASF licenses this file
# to you under the Apache License, Version 2.0 (the
# "License"); you may not use this file except in compliance
# with the License.  You may obtain a copy of the License at
#
#    https://www.apache.org/licenses/LICENSE-2.0
#
# Unless required by applicable law or agreed to in writing,
# software distributed under the License is distributed on an
# "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY
# KIND, either express or implied.  See the License for the
# specific language governing permissions and limitations
# under the License.
# ----------------------------------------------------------------------------

# ----------------------------------------------------------------------------
# Maven Start Up Batch script
#
# Required ENV vars:
# ------------------
#   JAVA_HOME - location of a JDK home dir
#
# Optional ENV vars
# -----------------
#   M2_HOME - location of maven2's installed home dir
#   MAVEN_OPTS - parameters passed to the Java VM when running Maven
#     e.g. to debug Maven itself, use
#       export MAVEN_OPTS="-Xdebug -Xrunjdwp:transport=dt_socket,server=y,suspend=y,address=8000"
#   MAVEN_SKIP_RC - flag to disable loading of mavenrc files
# ----------------------------------------------------------------------------

if [ -z "$MAVEN_SKIP_RC" ] ; then

  if [ -f /usr/local/etc/mavenrc ] ; then
    . /usr/local/etc/mavenrc
  fi

  if [ -f /etc/mavenrc ] ; then
    . /etc/mavenrc
  fi

  if [ -f "$HOME/.mavenrc" ] ; then
    . "$HOME/.mavenrc"
  fi

fi

# OS specific support.  $var _must_ be set to either true or false.
cygwin=false;
darwin=false;
mingw=false
case "`uname`" in
  CYGWIN*) cygwin=true ;;
  MINGW*) mingw=true;;
  Darwin*) darwin=true
           #
           # Look for the Apple JDKs first to preserve the existing behaviour, and then look
           # for other JDKs based on /usr/libexec/java_home. The JAVA_HOME variable is not
           # changed if it's already set.
           #
           if [ -z "$JAVA_HOME" ]; then
             if [ -x /usr/libexec/java_home ]; then
               JAVA_HOME="`/usr/libexec/java_home`"
             fi
           fi
           ;;
esac

if [ -z "$JAVA_HOME" ] ; then
  javaExecutable="`which javac`"
  if [ -n "$javaExecutable" ] && ! [ "`expr \"$javaExecutable\" : '\([^ ]*\)'`" = "no" ]; then
    # readlink(1) is not available as standard on Solaris 10.
    readLink=`which readlink`
    if [ ! `expr "$readLink" : '\([^ ]*\)'` = "no" ]; then
      if $darwin ; then
        javaHome="`dirname \"$javaExecutable\"`"
        javaExecutable="`cd \"$javaHome\" && pwd -P`/javac"
      else
        javaExecutable="`readlink -f \"$javaExecutable\"`"
      fi
      javaHome="`dirname \"$javaExecutable\"`"
      javaHome=`expr "$javaHome" : '\(.*\)/bin'`
      JAVA_HOME="$javaHome"
      export JAVA_HOME
    fi
  fi
fi

if [ -z "$JAVACMD" ] ; then
  if [ -n "$JAVA_HOME"  ] ; then
    if [ -x "$JAVA_HOME/jre/sh/java" ] ; then
      # IBM's JDK on AIX uses strange locations for the executables
      JAVACMD="$JAVA_HOME/jre/sh/java"
    else
      JAVACMD="$JAVA_HOME/bin/java"
    fi
  else
    JAVACMD="`\\unset -f command; \\command -v java`"
  fi
fi

if [ ! -x "$JAVACMD" ] ; then
  echo "Error: JAVA_HOME is not defined correctly." >&2
  echo "  We cannot execute $JAVA_HOME/bin/java" >&2
  exit 1
fi

if [ -z "$JAVA_HOME" ] ; then
  echo "Warning: JAVA_HOME environment variable is not set." >&2
fi

# For Cygwin, ensure paths are in UNIX format before anything is touched
if $cygwin ; then
  [ -n "$MAVEN_PROJECTBASEDIR" ] &&
  MAVEN_PROJECTBASEDIR=`cygpath --unix "$MAVEN_PROJECTBASEDIR"`
fi

# set MAVEN_PROJECTBASEDIR if not set
if [ -z "$MAVEN_PROJECTBASEDIR" ] ; then
  MAVEN_PROJECTBASEDIR=${MAVEN_BASEDIR:-"$PWD"}
fi

if [ -z "$MAVEN_HOME" ] ; then
  MAVEN_HOME="$MAVEN_PROJECTBASEDIR"
fi

# For Cygwin, switch paths to Windows format before running java
if $cygwin ; then
  [ -n "$JAVA_HOME" ] &&
    JAVA_HOME=`cygpath --windows "$JAVA_HOME"`
  [ -n "$MAVEN_HOME" ] &&
    MAVEN_HOME=`cygpath --windows "$MAVEN_HOME"`
  [ -n "$MAVEN_PROJECTBASEDIR" ] &&
    MAVEN_PROJECTBASEDIR=`cygpath --windows "$MAVEN_PROJECTBASEDIR"`
  [ -n "$CLASSPATH" ] &&
    CLASSPATH=`cygpath --path --windows "$CLASSPATH"`
  [ -n "$M2_REPO" ] &&
    M2_REPO=`cygpath --path --windows "$M2_REPO"`
fi

# For MinGW, ensure paths are in Unix format before anything is touched
if $mingw ; then
  [ -n "$JAVA_HOME" ] &&
    JAVA_HOME="`(cd "$JAVA_HOME" 2>/dev/null && pwd)`"
fi

# traverses directory structure from process work directory to filesystem root
# first directory with .mvn subdirectory is considered project base directory
find_maven_basedir() {
  basedir=`find_file_argument_basedir "$@"`
  wdir="${basedir}"

  while [ "$wdir" != '/' ] ; do
    if [ -d "$wdir/.mvn" ] ; then
      echo "$wdir"
      return 0
    fi
    wdir=`dirname "$wdir"`
  done
  # not found
  echo "${basedir}"
  return 1
}

find_file_argument_basedir() {
  basedir="${PWD}"

  for var in "$@" ; do
    if [ "$var" = "-f" ] || [ "$var" = "--file" ] ; then
      file_argument_seen=1
      continue
    elif [ -n "$file_argument_seen" ] ; then
      if [ -f "$var" ] ; then
        basedir=`dirname "$var"`
      elif [ -d "$var" ] ; then
        basedir="$var"
      fi
      break
    fi
  done

  if [ -d "${basedir}" ] ; then
    (cd "${basedir}" && pwd)
  else
    echo "${basedir}"
  fi
}

MAVEN_PROJECTBASEDIR=`find_maven_basedir "$@"`

CLASSPATH="$MAVEN_PROJECTBASEDIR/.mvn/wrapper/maven-wrapper.jar"

while [ $# -gt 0 ] ; do
  case "$1" in
    -v)
      MAVEN_VERSION="$2"
      shift; shift ;;
    -s)
      MAVEN_SETTINGS="$2"
      shift; shift ;;
    -DskipTests)
      SKIP_TESTS="-DskipTests"
      shift ;;
    -Dmaven.repo.local=*)
      LOCAL_REPO=`expr "$1" : '.*=\(.*\)'`
      shift ;;
    *)
      break ;;
  esac
done

export MAVEN_PROJECTBASEDIR
export MAVEN_HOME
export MAVEN_JAVA_EXE="$JAVACMD"

exec "$JAVACMD" \
  $MAVEN_OPTS \
  $MAVEN_DEBUG_OPTS \
  -classpath "$CLASSPATH" \
  "-Dmaven.multiModuleProjectDirectory=${MAVEN_PROJECTBASEDIR}" \
  org.apache.maven.wrapper.MavenWrapperMain \
  "$@"
