[![Backend CI](https://github.com/nessgira/lms-backend/actions/workflows/ci.yml/badge.svg)](https://github.com/nessgira/lms-backend/actions/workflows/ci.yml)

# LMS Application

![logo.png](images/logo.png)

At Switchfully we would like to have a modern Learning Management System to help everyone involved have the best learning experience.
For us it is very important that both following as teaching a course is pleasant experience.

Therefore we want to build an **LMS application**.

## High level analysis

Before the start of the project we typically conduct a High Level Analysis (HLA) phase.
The goal of this phase is to provide just enough upfront analysis to start the project without defining the complete blueprint of the application.
No coding!

### Business drivers (The Why)

The main **business drivers** for the application are:

- A overview of available courses and its details
- Tracking progression of students
- Fast and clear feedback system
- Easy to use

### Diagrams

In order to communicate about the architecture make use of diagrams. 
For inspiration you can take a look at the C4 Model (Simon Brown). 

## Non-functional requirements

### Project constraints

- Follow the SCRUM framework
    - Project kickoff
    - Sprint kickoff
    - Daily standup ((rotating) SCRUM master role)
    - Backlog refinement sessions at specific times with product owner (coaches)
    - Sprint review (Sprint backlog overview + Demo)
    - Retrospective
- These tools can be useful:
    - Scrum board (sprint backlog, user stories, technical tasks, story leads/pairs, impediments, ... )
        - Project backlog (up to date!) (user stories, technical tasks, ...)
        - Sprint backlog (estimated + commitment)
        - eg. Trello
    - a "Definition Of Done"
    - Walking skeleton (from frontend to backend)
    - Diagram

### Technology constraints
- Create a new GitHub repository
- Follow REST conventions (with JSON as the message / body format)
- Use Swagger to provide a readable document of your web-API
- A build pipeline (GitHub actions or Jenkins)
- Front-end: Angular
- Database: PostgreSQL
- Testing:
    - Goal: min. 80% coverage
    - Use a variety of tests (not just E2E tests)
- Authentication: Keycloak

#### For Java
- Use Spring Boot or Quarkus

#### For .NET
- Use ASP.NET Core Web Api
- Use AzureDevops for continuous integration
- Perform logging (use logging provided by .NET Core)
    - Certainly log all interactions with the application that can be defined as "errors"
        - E.g.: unauthorized access, illegal arguments, exceptions in general,...
- [Switchfully intake app](https://dev.azure.com/Switchfully-Intake/Switchfully-intake-app "Azure DevOps")


----------------------------------------
Questions we asked buisiness:



What is the difference between username and display name?

Display: what the dashboard and screen uses

Username is unqiue n db uuid





ACC-4

Email is not mentioned as editable in the story but username

Should be editalbe

It is has "Changing their email to an already existing email and pressing 'save'" assuming that email IS editable

Can users modify email or not?



COA-1: As a coach I can log into my account

No register page?

Do we seed coach users or make an admin make users with the coach ruole



Coahes should be reigstered by an admin

Register rputhg invitation link starting from student

Get credtials from an dadmin



CLA-1 ·  As a coach I can create a class

Does the class die with the coach -> is a class strictly tied to a coach?

NO

The coach that makes the class

When deleting the coash should not deelte the class

Needs one or more chas

Do class name have to be unique

Ex. One class Geometry II taught by John and Geometry II taught by, does that mean that

They teach different classes or they teach the same classes or both?

YES and unqiue and folloign a convention

TOPIC_DATE

CLA-2 · As a student I can choose my class in my profile

Can studetns enroll in mutiple classes or only one at a time?

ONE class at a time

Should a student pick a class when registering?

Suggestion: see profile info but have limited functionalities unless a class is picked (redirect to page picking a class)

Can be done alter after regsiteren



COU1 · As a coach I can create a course

Does it not need a description?

Can sure

Name unique?



MOD-1 · As a coach I can create a module

Can coaches only add modules to their own courses or can oother coaches do that too

Yes, only coashes tied to that class



SUB-1 · As a coach I can create a sub-module

Can a sub-mduole have a sub-module?

No



COD-1 · As a coach I can create a codelab

Is a codelab strictly tied to a course or a (sub)module? Or nothgin at all?

Yes, not striclty tied to a specifed submodle, yo can use for different



CDD-2 · As a student I can add a personal comment to the detail of a codelab

Note size?

Max. 1000 chars

Other optionss like mood or some subjective feeling too?

Yes business approves



PRO-2 · Sub-module marked as done

All codelabs of that course? -> 'of that sub-module'? YES







COURSE (subject) is tied to a class 
