
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.Locale" %>
<%@ page import="java.util.List" %>
<%@ page import="java.util.Map" %>
<%@ page import="com.careerpath.service.CareerRuleScoringService.ScoreReport" %>
<%@ page import="com.careerpath.service.LearningSuggestionService.LearningPlan" %>
<%@ page import="com.careerpath.service.LearningSuggestionService.SkillSuggestion" %>
<%@ page import="com.careerpath.service.LearningSuggestionService.Resource" %>

<%!
    private String esc(Object val) {
        if (val == null) return "";
        return String.valueOf(val).replace("&", "&amp;")
                .replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("'", "&#39;");
    }
%>

<%
    String ctx = request.getContextPath();

    String selectedCareerName =
            (String) request.getAttribute("selectedCareerName");

    String learningMessage =
            (String) request.getAttribute("learningMessage");

    List<Map<String, Object>> careerOptions =
            (List<Map<String, Object>>) request.getAttribute("careerOptions");

    Long selectedCareerId =
            (Long) request.getAttribute("selectedCareerId");

    String careerQuery = selectedCareerId == null
            ? ""
            : "?careerId=" + selectedCareerId;

    if (careerOptions == null) {
        careerOptions = java.util.Collections.emptyList();
    }

    ScoreReport report =
            (ScoreReport) request.getAttribute("learningScoreReport");

    LearningPlan plan =
            (LearningPlan) request.getAttribute("learningPlan");

    String userRole = String.valueOf(session.getAttribute("userRole"));

    if ("null".equalsIgnoreCase(userRole)) {
        userRole = "Student";
    }

    String headerName =
            (String) session.getAttribute("userName");
%>

<!DOCTYPE html>
<html lang="en">

<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">

    <title>Learning Suggestion | Career Path</title>

    <link rel="stylesheet"
          href="<%= esc(ctx) %>/style.css">

    <link rel="stylesheet"
          href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css">

    <style>
        :root {
            --ls-ink: #342d64;
            --ls-purple: #786bc4;
            --ls-lilac: #f0edfc;
            --ls-muted: #827c91;
            --ls-line: #e9e4f2;
            --ls-bg: #fbfaff;
        }

        .ls-page {
            max-width: 1220px;
            margin: 0 auto;
            padding: 18px 24px 70px;
        }

        /* HERO */

/* =========================================
   LEARNING SUGGESTION HERO
   Matching Profile Analysis design
========================================= */

.ls-hero {
    padding: 48px 16px 40px;
    margin: 12px auto 8px;
    text-align: center;
    display: block;
    border: none;
    border-radius: 0;
    background: transparent;
    box-shadow: none;
}

.ls-overline {
    display: block;
    color: #746EB5;
    font-size: 11px;
    font-weight: 700;
    letter-spacing: 1.5px;
}

.ls-hero h2 {
    margin: 13px 0 14px;
    font-size: clamp(30px, 3.4vw, 45px);
    font-weight: 700;
    line-height: 1.2;
    letter-spacing: -0.8px;
    color: #342D64;
}

.ls-hero h2 span {
    color: #948AF3;
}

.ls-hero p {
    max-width: 700px;
    margin: 0 auto;
    font-size: 14px;
    line-height: 1.8;
    color: #837D91;
}

.ls-hero-icon {
    width: 60px;
    height: 60px;
    margin: 26px auto 0;
    border-radius: 50%;
    background: #DDF3F2;
    color: #477D74;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 26px;
}

@media (max-width: 700px) {
    .ls-hero {
        padding: 35px 7px 30px;
    }
}

        /* CAREER SELECTOR */

        .ls-career {
            display: flex;
            align-items: center;
            gap: 18px;
            padding: 20px 23px;
            margin-bottom: 22px;
            background: #fff;
            border: 1px solid var(--ls-line);
            border-radius: 20px;
            box-shadow: 0 7px 22px rgba(54,44,91,.035);
        }

        .ls-career-icon {
            width: 54px;
            height: 54px;
            flex: 0 0 54px;
            border-radius: 16px;
            display: grid;
            place-items: center;
            background: #eeebfc;
            color: #776ac4;
            font-size: 24px;
        }

        .ls-career-copy {
            flex: 1;
            min-width: 0;
        }

        .ls-career-label {
            font-size: 10px;
            font-weight: 800;
            letter-spacing: 1.2px;
            color: #918aa0;
        }

        .ls-career h3 {
            font-size: 21px;
            color: var(--ls-ink);
            margin: 4px 0;
        }

        .ls-career p {
            font-size: 12px;
            color: var(--ls-muted);
            margin: 0;
        }

        .ls-career-form {
            width: min(310px, 100%);
        }

        .ls-career-form label,
        .ls-filter label {
            display: block;
            font-size: 11px;
            font-weight: 700;
            color: #777087;
            margin-bottom: 6px;
        }

        .ls-career-form select,
        .ls-filter select,
        .ls-search {
            width: 100%;
            height: 42px;
            padding: 0 12px;
            border: 1px solid #e4deef;
            border-radius: 11px;
            background: #fff;
            color: #514a70;
            font: inherit;
            font-size: 13px;
        }

        /* SUMMARY CARDS */

        .ls-stats {
            display: grid;
            grid-template-columns: repeat(3, minmax(0,1fr));
            gap: 13px;
            margin: 0 0 24px;
        }

        .ls-stat {
            display: flex;
            align-items: center;
            gap: 13px;
            padding: 17px 18px;
            border: 1px solid var(--ls-line);
            border-radius: 17px;
            background: #fff;
            min-width: 0;
        }

        .ls-stat-icon {
            width: 42px;
            height: 42px;
            flex: 0 0 42px;
            display: grid;
            place-items: center;
            border-radius: 13px;
            background: #f0edfc;
            color: #776ac4;
            font-size: 19px;
        }

        .ls-stat:nth-child(2) .ls-stat-icon {
            background: #eaf6f3;
            color: #4d988d;
        }

        .ls-stat:nth-child(3) .ls-stat-icon {
            background: #fff3e9;
            color: #c58b51;
        }

        .ls-stat strong {
            display: block;
            font-size: 22px;
            line-height: 1.1;
            color: var(--ls-ink);
        }

        .ls-stat span {
            display: block;
            font-size: 11px;
            color: var(--ls-muted);
            margin-top: 5px;
        }

        /* SECTION HEADER */

        .ls-section-head {
            display: flex;
            justify-content: space-between;
            align-items: end;
            gap: 15px;
            margin: 28px 0 15px;
        }

        .ls-section-head h3 {
            font-size: 20px;
            color: var(--ls-ink);
            margin: 0 0 5px;
        }

        .ls-section-head p {
            font-size: 12px;
            line-height: 1.6;
            color: var(--ls-muted);
            margin: 0;
        }

        /* FILTER BAR */

        .ls-filter-bar {
            display: flex;
            align-items: end;
            gap: 12px;
            padding: 15px;
            margin-bottom: 16px;
            background: #fff;
            border: 1px solid var(--ls-line);
            border-radius: 16px;
        }

        .ls-filter {
            width: 220px;
            flex: 0 0 220px;
        }

        .ls-search-wrap {
            flex: 1;
            min-width: 160px;
        }

        .ls-filter-count {
            font-size: 11px;
            color: #817a91;
            padding: 0 2px 12px;
            white-space: nowrap;
        }

        /* SKILL CARDS */

        .ls-grid {
            display: grid;
            grid-template-columns: repeat(2, minmax(0,1fr));
            gap: 16px;
        }

        .ls-item {
            min-width: 0;
            padding: 20px;
            background: #fff;
            border: 1px solid var(--ls-line);
            border-radius: 19px;
            box-shadow: 0 6px 22px rgba(54,44,91,.035);
        }

        .ls-item-head {
            display: flex;
            align-items: flex-start;
            gap: 12px;
            margin-bottom: 12px;
        }

        .ls-number {
            width: 35px;
            height: 35px;
            flex: 0 0 35px;
            display: grid;
            place-items: center;
            border-radius: 12px;
            background: #eeeafd;
            color: #7467bd;
            font-weight: 800;
            font-size: 13px;
        }

        .ls-item h4 {
            font-size: 17px;
            line-height: 1.4;
            color: #3c3569;
            margin: 0 0 5px;
            overflow-wrap: anywhere;
        }

        .ls-kind {
            font-size: 11px;
            color: #8c859a;
        }

        .ls-gap-note {
            font-size: 12px;
            line-height: 1.7;
            color: var(--ls-muted);
            margin: 0;
        }

        /* RESOURCE CARDS */

        .ls-resources {
            border-top: 1px solid #f0edf5;
            padding-top: 14px;
            margin-top: 15px;
        }

        .ls-resources-title {
            font-size: 10px;
            font-weight: 800;
            letter-spacing: 1.1px;
            color: #7669b9;
            margin: 0 0 10px;
        }

        .ls-resource {
            display: grid;
            grid-template-columns: 66px minmax(0,1fr);
            gap: 12px;
            padding: 11px;
            margin: 9px 0;
            border: 1px solid #eeeaf5;
            border-radius: 14px;
            background: #fcfbff;
        }

        .ls-resource-cover {
            width: 66px;
            height: 66px;
            border-radius: 11px;
            display: grid;
            place-items: center;
            background: linear-gradient(145deg,#efebff,#e4f4f0);
            color: #7669c3;
            font-size: 25px;
        }

        .ls-resource:nth-of-type(odd) .ls-resource-cover {
            background: linear-gradient(145deg,#fff0e7,#f5eaff);
            color: #b27a91;
        }

        .ls-resource-body {
            min-width: 0;
        }

        .ls-resource a {
            display: inline-flex;
            align-items: center;
            gap: 6px;
            text-decoration: none;
            color: #6254ae;
            font-size: 13px;
            font-weight: 800;
            line-height: 1.5;
            overflow-wrap: anywhere;
        }

        .ls-resource strong {
            color: #4d4675;
            font-size: 13px;
            overflow-wrap: anywhere;
        }

        .ls-resource small {
            display: block;
            color: #8a8298;
            font-size: 10px;
            margin-top: 4px;
        }

        .ls-resource p {
            font-size: 11px;
            line-height: 1.6;
            color: #797389;
            margin: 6px 0 0;
        }

        /* EMPTY AND MESSAGE PANELS */

        .ls-empty-resource,
        .ls-message {
            border-radius: 13px;
            background: #f8f7fc;
            padding: 14px;
            color: #80798e;
            font-size: 12px;
            line-height: 1.7;
        }

        .ls-panel {
            padding: 23px;
            margin: 18px 0;
            background: #fff;
            border: 1px solid var(--ls-line);
            border-radius: 19px;
        }

        .ls-panel h3 {
            font-size: 18px;
            color: var(--ls-ink);
            margin: 0 0 9px;
        }

        .ls-muted {
            font-size: 13px;
            line-height: 1.75;
            color: var(--ls-muted);
        }

        .ls-actions {
            display: flex;
            gap: 10px;
            flex-wrap: wrap;
            margin-top: 16px;
        }

        .ls-button {
            display: inline-flex;
            align-items: center;
            gap: 8px;
            text-decoration: none;
            background: #786bc4;
            color: #fff;
            padding: 11px 15px;
            border-radius: 11px;
            font-size: 12px;
            font-weight: 700;
        }

        .ls-button.secondary {
            color: #6254ab;
            background: #f0edfb;
        }

        .ls-note {
            font-size: 11px;
            color: #817b90;
            line-height: 1.7;
            margin: 13px 0 0;
        }

        .ls-hidden {
            display: none !important;
        }

        /* RESPONSIVE */

        @media(max-width:900px) {
            .ls-grid {
                grid-template-columns: 1fr;
            }

            .ls-hero {
                grid-template-columns: 1fr;
            }

            .ls-hero-art {
                display: none;
            }
        }

        @media(max-width:650px) {
            .ls-page {
                padding: 12px 13px 50px;
            }

            .ls-hero {
                padding: 25px 21px;
            }

            .ls-career {
                align-items: flex-start;
                flex-wrap: wrap;
                padding: 17px;
            }

            .ls-career-form {
                width: 100%;
            }

            .ls-stats {
                grid-template-columns: 1fr;
            }

            .ls-filter-bar {
                align-items: stretch;
                flex-direction: column;
            }

            .ls-filter {
                width: 100%;
                flex: auto;
            }

            .ls-filter-count {
                padding: 0;
            }

            .ls-section-head {
                align-items: flex-start;
                flex-direction: column;
            }
        }


/* =========================================
   REQUIREMENT TYPE COLOURS
========================================= */

.ls-item {
    border-left: 4px solid #948AF3;
    transition: transform .2s ease, box-shadow .2s ease;
}

.ls-item:hover {
    transform: translateY(-3px);
    box-shadow: 0 10px 25px rgba(52,45,100,.08);
}

/* Technical Skill - Lavender */

.ls-item.type-technical {
    border-left-color: #948AF3;
}

.ls-item.type-technical .ls-number {
    background: #F0EBFF;
    color: #7964C5;
}

.ls-item.type-technical .ls-kind {
    color: #7964C5;
}

/* Tool / Technology - Mint */

.ls-item.type-tool {
    border-left-color: #79C9AD;
}

.ls-item.type-tool .ls-number {
    background: #E5F6F0;
    color: #398B73;
}

.ls-item.type-tool .ls-kind {
    color: #398B73;
}

@media (max-width: 700px) {
    .ls-career {
        align-items: flex-start;
        flex-wrap: wrap;
    }

    .ls-career-form {
        width: 100%;
    }

    .ls-stats {
        grid-template-columns: 1fr;
    }
}


/* =====================================
   CAREER READINESS MISSION LIST
===================================== */

.mission-list {
    display: flex;
    flex-direction: column;
    gap: 17px;
}

.mission-item {
    display: grid;
    grid-template-columns: 48px minmax(0, 1fr);
    gap: 17px;
    padding: 22px;
    background: #fff;
    border: 1px solid #e9e4f2;
    border-left: 5px solid #948AF3;
    border-radius: 19px;
    box-shadow: 0 5px 20px rgba(52,45,100,.035);
    transition: .2s ease;
}

.mission-item:hover {
    transform: translateY(-2px);
    box-shadow: 0 10px 25px rgba(52,45,100,.07);
}

.mission-item.technical {
    border-left-color: #948AF3;
}

.mission-item.tool {
    border-left-color: #79C9AD;
}

.mission-number {
    width: 43px;
    height: 43px;
    display: grid;
    place-items: center;
    border-radius: 14px;
    background: #F0EBFF;
    color: #7964C5;
    font-weight: 800;
    font-size: 13px;
}

.mission-item.tool .mission-number {
    background: #E5F6F0;
    color: #398B73;
}

.mission-content {
    min-width: 0;
}

.mission-top {
    display: flex;
    justify-content: space-between;
    align-items: flex-start;
    gap: 15px;
}

.mission-type {
    display: inline-flex;
    align-items: center;
    gap: 6px;
    font-size: 11px;
    font-weight: 700;
    color: #7964C5;
}

.mission-item.tool .mission-type {
    color: #398B73;
}

.mission-top h3 {
    margin: 7px 0;
    color: #342D64;
    font-size: 20px;
}

.mission-status {
    display: inline-flex;
    align-items: center;
    gap: 6px;
    padding: 7px 10px;
    border-radius: 20px;
    background: #F5F3FA;
    color: #827C91;
    font-size: 10px;
    white-space: nowrap;
}

.mission-description {
    color: #827C91;
    font-size: 13px;
    line-height: 1.7;
    margin: 8px 0 13px;
}

.mission-meta {
    display: flex;
    flex-wrap: wrap;
    gap: 17px;
    color: #827C91;
    font-size: 11px;
    padding-bottom: 15px;
    border-bottom: 1px solid #F0EDF5;
}

.mission-meta i {
    margin-right: 4px;
}

.mission-details {
    margin-top: 13px;
}

.mission-details summary {
    display: flex;
    justify-content: space-between;
    align-items: center;
    cursor: pointer;
    list-style: none;
    color: #7566BF;
    font-size: 12px;
    font-weight: 700;
}

.mission-details summary::-webkit-details-marker {
    display: none;
}

.mission-details summary span {
    display: flex;
    align-items: center;
    gap: 8px;
}

.mission-chevron {
    transition: transform .2s;
}

.mission-details[open] .mission-chevron {
    transform: rotate(180deg);
}

.mission-resources {
    margin-top: 15px;
    padding: 16px;
    border-radius: 14px;
    background: #FAF9FE;
}

.mission-resources h4 {
    margin: 0 0 12px;
    color: #4A426F;
    font-size: 13px;
}

.mission-resource {
    display: flex;
    align-items: center;
    gap: 13px;
    padding: 12px;
    margin-top: 9px;
    border: 1px solid #EAE6F2;
    border-radius: 13px;
    background: #fff;
}

.mission-resource-icon {
    flex: 0 0 43px;
    width: 43px;
    height: 43px;
    display: grid;
    place-items: center;
    border-radius: 12px;
    background: #F0EBFF;
    color: #7964C5;
    font-size: 19px;
}

.mission-item.tool .mission-resource-icon {
    background: #E5F6F0;
    color: #398B73;
}

.mission-resource-info {
    flex: 1;
    min-width: 0;
}

.mission-resource-info strong {
    display: block;
    font-size: 12px;
    color: #514879;
    overflow-wrap: anywhere;
}

.mission-resource-info span {
    display: block;
    margin-top: 4px;
    font-size: 10px;
    color: #928BA0;
}

.mission-resource-info p {
    margin: 5px 0 0;
    font-size: 11px;
    line-height: 1.6;
    color: #827C91;
}

.mission-open {
    width: 34px;
    height: 34px;
    flex: 0 0 34px;
    display: grid;
    place-items: center;
    border-radius: 10px;
    background: #F0EBFF;
    color: #7964C5;
    text-decoration: none;
}

.mission-empty {
    padding: 13px;
    background: white;
    border-radius: 10px;
    color: #827C91;
    font-size: 12px;
}

@media(max-width:600px) {
    .mission-item {
        grid-template-columns: 36px minmax(0, 1fr);
        gap: 11px;
        padding: 15px;
    }

    .mission-number {
        width: 35px;
        height: 35px;
    }

    .mission-top {
        flex-direction: column;
    }

    .mission-resource {
        align-items: flex-start;
    }
}

/* =========================================
   CAREER GROWTH JOURNEY - COLOURFUL DESIGN
========================================= */

.growth-hero {
    position: relative;
    overflow: hidden;
    min-height: 245px;
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 25px;
    padding: 36px 42px;
    margin: 12px 0 25px;
    border: 1px solid #E7DFF6;
    border-radius: 25px;
    background: linear-gradient(
        115deg,
        #F0EAFE 0%,
        #F8F2FF 48%,
        #E6F6F1 100%
    );
}

.growth-hero-content {
    position: relative;
    z-index: 2;
    max-width: 650px;
}

.growth-eyebrow,
.growth-small-label {
    color: #7964C5;
    font-size: 10px;
    font-weight: 800;
    letter-spacing: 1.5px;
}

.growth-eyebrow i {
    margin-right: 5px;
}

.growth-hero h2 {
    margin: 14px 0 10px;
    color: #342D64;
    font-size: clamp(28px, 3.2vw, 41px);
    line-height: 1.18;
    font-weight: 800;
}

.growth-hero h2 span {
    color: #9282E5;
}

.growth-hero p {
    max-width: 570px;
    margin: 0;
    color: #827B94;
    font-size: 13px;
    line-height: 1.8;
}

.growth-hero-art {
    position: relative;
    width: 170px;
    height: 170px;
    flex: 0 0 170px;
    display: grid;
    place-items: center;
}

.growth-art-circle {
    width: 120px;
    height: 120px;
    display: grid;
    place-items: center;
    border-radius: 38px;
    background: linear-gradient(145deg, #A99AF0, #796BC4);
    color: #fff;
    font-size: 52px;
    transform: rotate(-7deg);
    box-shadow: 0 15px 30px rgba(121,107,196,.22);
}

.growth-art-star {
    position: absolute;
    color: #D39D59;
    font-size: 25px;
}

.star-one { top: 12px; right: 18px; }
.star-two { bottom: 16px; left: 10px; color: #69B99E; }
.star-three { top: 65px; left: 0; color: #B39AE8; }

.growth-decoration-one,
.growth-decoration-two {
    position: absolute;
    border-radius: 50%;
    pointer-events: none;
}

.growth-decoration-one {
    width: 210px;
    height: 210px;
    right: 100px;
    top: -145px;
    background: rgba(255,255,255,.32);
}

.growth-decoration-two {
    width: 150px;
    height: 150px;
    right: 260px;
    bottom: -120px;
    background: rgba(255,255,255,.35);
}

/* =========================================
   DEVELOPMENT OVERVIEW
========================================= */

.growth-overview {
    padding: 23px;
    margin-bottom: 27px;
    background: #fff;
    border: 1px solid #EBE5F3;
    border-radius: 21px;
    box-shadow: 0 7px 22px rgba(54,44,91,.035);
}

.growth-overview-heading {
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 15px;
    margin-bottom: 19px;
}

.growth-overview-heading h3 {
    color: #342D64;
    font-size: 19px;
    margin: 7px 0 4px;
}

.growth-overview-heading p {
    color: #898297;
    font-size: 11px;
    margin: 0;
    line-height: 1.6;
}

.growth-overview-icon {
    width: 52px;
    height: 52px;
    display: grid;
    place-items: center;
    border-radius: 16px;
    background: #FFF0E4;
    color: #D18A51;
    font-size: 23px;
}

.growth-stat-grid {
    display: grid;
    grid-template-columns: repeat(3, minmax(0,1fr));
    gap: 13px;
}

.growth-stat {
    display: flex;
    align-items: center;
    gap: 12px;
    padding: 15px;
    border-radius: 15px;
    min-width: 0;
}

.purple-stat { background: #F1EDFF; }
.mint-stat { background: #E8F7F1; }
.peach-stat { background: #FFF1E8; }

.growth-stat-icon {
    width: 41px;
    height: 41px;
    flex: 0 0 41px;
    display: grid;
    place-items: center;
    border-radius: 13px;
    font-size: 18px;
}

.purple-stat .growth-stat-icon {
    color: #7964C5;
    background: #E2D9FF;
}

.mint-stat .growth-stat-icon {
    color: #398B73;
    background: #D2F0E4;
}

.peach-stat .growth-stat-icon {
    color: #C17A46;
    background: #FFE2CC;
}

.growth-stat strong {
    display: block;
    color: #342D64;
    font-size: 22px;
}

.growth-stat span {
    display: block;
    color: #817A91;
    font-size: 10px;
    margin-top: 3px;
}

.growth-encouragement {
    display: flex;
    align-items: center;
    gap: 10px;
    padding: 12px 14px;
    margin-top: 15px;
    border-radius: 11px;
    background: #F7F4FF;
    color: #7669B9;
    font-size: 11px;
    line-height: 1.6;
}

.growth-encouragement i {
    color: #D39D59;
    font-size: 17px;
}

/* =========================================
   DEVELOPMENT GOALS HEADING
========================================= */

.growth-section-heading {
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 15px;
    margin: 28px 0 17px;
}

.growth-section-heading h3 {
    color: #342D64;
    font-size: 21px;
    margin: 7px 0 5px;
}

.growth-section-heading p {
    color: #898297;
    font-size: 12px;
    margin: 0;
    line-height: 1.6;
}

.growth-goal-count {
    padding: 10px 14px;
    background: #F0EBFF;
    color: #7964C5;
    border-radius: 12px;
    font-size: 11px;
    font-weight: 800;
    white-space: nowrap;
}

/* =========================================
   DEVELOPMENT GOAL CARDS
========================================= */

.growth-goals {
    display: flex;
    flex-direction: column;
    gap: 17px;
}

.growth-goal {
    overflow: hidden;
    background: #fff;
    border: 1px solid #EAE5F2;
    border-left: 5px solid #948AF3;
    border-radius: 19px;
    box-shadow: 0 5px 19px rgba(54,44,91,.04);
    transition: transform .2s, box-shadow .2s;
}

.growth-goal:hover {
    transform: translateY(-2px);
    box-shadow: 0 11px 25px rgba(54,44,91,.075);
}

.growth-goal.goal-tool {
    border-left-color: #6FC5A5;
}

.growth-goal.goal-technical {
    border-left-color: #9585EB;
}

.growth-goal-main {
    display: grid;
    grid-template-columns: 37px 65px minmax(0,1fr) auto;
    align-items: center;
    gap: 15px;
    padding: 22px;
}

.growth-goal-number {
    width: 37px;
    height: 37px;
    display: grid;
    place-items: center;
    border-radius: 12px;
    background: #F0EBFF;
    color: #7964C5;
    font-size: 12px;
    font-weight: 800;
}

.goal-tool .growth-goal-number {
    background: #E4F5EE;
    color: #398B73;
}

.growth-goal-icon {
    width: 65px;
    height: 65px;
    display: grid;
    place-items: center;
    border-radius: 19px;
    background: linear-gradient(145deg,#E8E0FF,#F3EEFF);
    color: #7964C5;
    font-size: 27px;
}

.goal-tool .growth-goal-icon {
    background: linear-gradient(145deg,#D9F3E8,#ECFAF4);
    color: #398B73;
}

.growth-goal-category {
    color: #7964C5;
    font-size: 10px;
    font-weight: 800;
    letter-spacing: .3px;
}

.goal-tool .growth-goal-category {
    color: #398B73;
}

.growth-goal-content h3 {
    margin: 7px 0 6px;
    color: #342D64;
    font-size: 19px;
    overflow-wrap: anywhere;
}

.growth-goal-content p {
    color: #827B91;
    font-size: 12px;
    line-height: 1.7;
    margin: 0;
}

.growth-goal-meta {
    display: flex;
    flex-wrap: wrap;
    gap: 15px;
    margin-top: 12px;
}

.growth-goal-meta span {
    color: #898297;
    font-size: 10px;
}

.growth-goal-meta i {
    margin-right: 4px;
    color: #9A8BD8;
}

.goal-tool .growth-goal-meta i {
    color: #54A98C;
}

.growth-goal-status {
    display: inline-flex;
    align-items: center;
    gap: 6px;
    padding: 8px 10px;
    border-radius: 20px;
    background: #FFF4E8;
    color: #B7804D;
    font-size: 10px;
    white-space: nowrap;
}

/* =========================================
   EXPLORE LEARNING RESOURCES BUTTON
========================================= */

.growth-details {
    margin: 0 22px 20px;
    border-top: 1px solid #F0EDF5;
    padding-top: 15px;
}

.growth-details summary {
    display: flex;
    align-items: center;
    justify-content: space-between;
    cursor: pointer;
    list-style: none;
}

.growth-details summary::-webkit-details-marker {
    display: none;
}

.growth-explore-button {
    min-height: 46px;
    padding: 0 16px;
    border-radius: 11px;
    background: linear-gradient(100deg,#796BC4,#9989E8);
    color: #fff;
    font-size: 12px;
    font-weight: 800;
    transition: .2s;
}

.growth-explore-button:hover {
    background: linear-gradient(100deg,#6658B0,#8474D4);
    box-shadow: 0 6px 16px rgba(121,107,196,.2);
}

.growth-explore-button span {
    display: flex;
    align-items: center;
    gap: 9px;
}

.growth-chevron {
    transition: transform .2s;
}

.growth-details[open] .growth-chevron {
    transform: rotate(180deg);
}

.goal-tool .growth-explore-button {
    background: linear-gradient(100deg,#429A7C,#69BFA0);
}

.goal-tool .growth-explore-button:hover {
    background: linear-gradient(100deg,#328467,#50A98B);
}

/* =========================================
   EXPANDED LEARNING MATERIALS
========================================= */

.growth-resource-area {
    padding: 19px;
    margin-top: 13px;
    border-radius: 14px;
    background: #F9F7FF;
    border: 1px solid #ECE7F6;
}

.goal-tool .growth-resource-area {
    background: #F4FBF7;
    border-color: #E2F2E9;
}

.growth-resource-heading {
    display: flex;
    justify-content: space-between;
    align-items: center;
}

.growth-resource-heading span {
    color: #7964C5;
    font-size: 10px;
    font-weight: 800;
    letter-spacing: 1px;
}

.goal-tool .growth-resource-heading span {
    color: #398B73;
}

.growth-resource-heading h4 {
    color: #342D64;
    font-size: 17px;
    margin: 6px 0;
}

.growth-resource-heading-icon {
    width: 43px;
    height: 43px;
    display: grid;
    place-items: center;
    border-radius: 13px;
    background: #E9E2FF;
    color: #7964C5;
    font-size: 19px;
}

.goal-tool .growth-resource-heading-icon {
    background: #DDF3E8;
    color: #398B73;
}

.growth-resource-intro {
    color: #827B91;
    font-size: 11px;
    line-height: 1.7;
    margin: 7px 0 14px;
}

.growth-resource-card {
    display: grid;
    grid-template-columns: 27px 45px minmax(0,1fr) auto;
    align-items: center;
    gap: 12px;
    padding: 13px;
    margin-top: 10px;
    background: #fff;
    border: 1px solid #ECE7F3;
    border-radius: 13px;
}

.growth-resource-index {
    color: #9485D7;
    font-size: 11px;
    font-weight: 800;
}

.growth-resource-icon {
    width: 45px;
    height: 45px;
    display: grid;
    place-items: center;
    border-radius: 13px;
    background: #F0EBFF;
    color: #7964C5;
    font-size: 19px;
}

.goal-tool .growth-resource-icon {
    background: #E4F5EE;
    color: #398B73;
}

.growth-resource-info {
    min-width: 0;
}

.growth-resource-info strong {
    display: block;
    color: #514879;
    font-size: 12px;
    overflow-wrap: anywhere;
}

.growth-resource-info span {
    display: inline-block;
    margin-top: 4px;
    padding: 3px 7px;
    border-radius: 6px;
    background: #F0EBFF;
    color: #7964C5;
    font-size: 9px;
    font-weight: 700;
}

.goal-tool .growth-resource-info span {
    background: #E4F5EE;
    color: #398B73;
}

.growth-resource-info p {
    color: #827B91;
    font-size: 10px;
    line-height: 1.6;
    margin: 5px 0 0;
}

.growth-resource-link {
    display: inline-flex;
    align-items: center;
    gap: 6px;
    padding: 9px 12px;
    border-radius: 9px;
    background: #F0EBFF;
    color: #7964C5;
    font-size: 10px;
    font-weight: 800;
    text-decoration: none;
    white-space: nowrap;
}

.goal-tool .growth-resource-link {
    background: #E4F5EE;
    color: #398B73;
}

.growth-resource-link:hover {
    filter: brightness(.96);
}

.growth-resource-footer {
    display: flex;
    align-items: center;
    gap: 9px;
    margin-top: 14px;
    padding: 11px;
    border-radius: 10px;
    background: #FFF4E9;
    color: #A77A4E;
    font-size: 10px;
    line-height: 1.6;
}

.growth-resource-footer i {
    font-size: 16px;
}

.growth-no-resource {
    padding: 14px;
    border-radius: 10px;
    background: #fff;
    color: #827B91;
    font-size: 11px;
}

/* FILTER SUPPORT */

.ls-hidden {
    display: none !important;
}

/* RESPONSIVE */

@media(max-width:800px) {
    .growth-hero {
        padding: 27px;
    }

    .growth-hero-art {
        width: 115px;
        height: 115px;
        flex-basis: 115px;
    }

    .growth-art-circle {
        width: 85px;
        height: 85px;
        font-size: 37px;
        border-radius: 27px;
    }

    .growth-stat-grid {
        grid-template-columns: 1fr;
    }

    .growth-goal-main {
        grid-template-columns: 34px 53px minmax(0,1fr);
        gap: 11px;
    }

    .growth-goal-icon {
        width: 53px;
        height: 53px;
    }

    .growth-goal-side {
        grid-column: 3;
    }
}

@media(max-width:550px) {
    .growth-hero {
        padding: 23px 19px;
    }

    .growth-hero-art {
        display: none;
    }

    .growth-hero h2 {
        font-size: 29px;
    }

    .growth-section-heading {
        align-items: flex-start;
    }

    .growth-goal-main {
        grid-template-columns: 32px minmax(0,1fr);
    }

    .growth-goal-icon {
        display: none;
    }

    .growth-goal-content {
        grid-column: 2;
    }

    .growth-goal-side {
        grid-column: 2;
    }

    .growth-details {
        margin-left: 14px;
        margin-right: 14px;
    }

    .growth-resource-card {
        grid-template-columns: 22px 40px minmax(0,1fr);
    }

    .growth-resource-link {
        grid-column: 3;
        justify-self: start;
    }
}


    
/* =========================================
   TYPOGRAPHY ALIGNMENT
   Match Profile Analysis page scale
========================================= */
.ls-page,
.ls-page * {
    font-family: inherit;
}

.ls-page {
    font-size: 13px;
    line-height: 1.65;
}

.ls-page p,
.ls-page .ls-muted,
.ls-page .ls-gap-note,
.ls-page .growth-resource-intro,
.ls-page .growth-encouragement {
    font-size: 13px;
    line-height: 1.7;
}

.ls-page .ls-career-label,
.ls-page .ls-filter label,
.ls-page .ls-career-form label,
.ls-page .growth-eyebrow,
.ls-page .growth-small-label,
.ls-page .growth-goal-category,
.ls-page .growth-resource-footer {
    font-size: 11px;
}

.ls-page .ls-career h3,
.ls-page .ls-section-head h3,
.ls-page .growth-overview-heading h3,
.ls-page .growth-section-heading h3,
.ls-page .growth-resource-heading h3 {
    font-size: 20px;
    line-height: 1.35;
}

.ls-page .ls-item h4,
.ls-page .growth-goal-content h4,
.ls-page .growth-resource-info h4 {
    font-size: 16px;
    line-height: 1.45;
}

.ls-page .ls-resource a,
.ls-page .ls-resource strong,
.ls-page .growth-resource-info a,
.ls-page .growth-resource-info strong {
    font-size: 13px;
    line-height: 1.5;
}

.ls-page .ls-resource p,
.ls-page .ls-resource small,
.ls-page .ls-kind,
.ls-page .ls-note,
.ls-page .ls-message,
.ls-page .ls-empty-resource,
.ls-page .ls-filter-count,
.ls-page .growth-goal-meta,
.ls-page .growth-resource-footer {
    font-size: 12px;
    line-height: 1.6;
}

.ls-page .ls-button,
.ls-page .growth-explore-button,
.ls-page .ls-career-form select,
.ls-page .ls-filter select,
.ls-page .ls-search {
    font-size: 13px;
}

.ls-page .growth-hero h2 {
    font-size: clamp(30px, 3.4vw, 45px);
    line-height: 1.2;
}

.ls-page .growth-hero p {
    font-size: 14px;
    line-height: 1.8;
}

@media (max-width: 550px) {
    .ls-page .growth-hero h2 {
        font-size: 29px;
    }
}
</style>
</head>

<body class="dashboard-body">

<div class="student-dashboard">

    <% request.setAttribute("activeStudentNav", "learning"); %>

    <%@ include file="/student/studentSidebar.jspf" %>

    <main class="student-main">

        <div class="ls-page">

            <!-- PAGE HEADER -->

            <header class="dashboard-header">

                <div class="dashboard-header-left">

                    <button type="button"
                            class="sidebar-toggle"
                            id="sidebarToggle"
                            aria-label="Toggle sidebar">
                        <i class="bi bi-list"></i>
                    </button>

                    <div>
                        <h1>Learning Suggestion</h1>
                        <p>
                            Discover curated resources for the skills
                            connected to your selected IT career.
                        </p>
                    </div>

                </div>

                <% if (headerName != null && !headerName.isBlank()) { %>

                <div class="dashboard-user feature-header-user">

                    <div class="dashboard-avatar">
                        <a href="<%= esc(ctx) %>/student/profile"
                           aria-label="Open my profile">
                            <i class="bi bi-person-fill"></i>
                        </a>
                    </div>

                    <div>
                        <strong><%= esc(headerName) %></strong>
                        <span><%= esc(userRole) %></span>
                    </div>

                </div>

                <% } %>

            </header>

            <!-- HERO -->         
<section class="growth-hero">

    <div class="growth-hero-decoration growth-decoration-one"></div>
    <div class="growth-hero-decoration growth-decoration-two"></div>

    <div class="growth-hero-content">

        <span class="growth-eyebrow">
            <i class="bi bi-stars"></i>
            YOUR CAREER GROWTH JOURNEY
        </span>

        <h2>
            Grow Your Skills.<br>
            <span>Build Your Future.</span>
        </h2>

        <p>
            Discover learning opportunities and strengthen the
            competencies needed to become career-ready.
        </p>

    </div>

    <div class="growth-hero-art">
        <div class="growth-art-circle">
            <i class="bi bi-mortarboard-fill"></i>
        </div>
        <span class="growth-art-star star-one">✦</span>
        <span class="growth-art-star star-two">✧</span>
        <span class="growth-art-star star-three">✦</span>
    </div>

</section>

            <!-- CAREER SELECTOR -->

            <section class="ls-career">

                <div class="ls-career-icon">
                    <i class="bi bi-briefcase"></i>
                </div>

                <div class="ls-career-copy">

                    <span class="ls-career-label">
                        SELECTED CAREER
                    </span>

                    <h3>
                        <%= selectedCareerName == null
                                ? "Choose a career to begin"
                                : esc(selectedCareerName) %>
                    </h3>

                    <p>
                        Learning suggestions are generated from
                        the career you select.
                    </p>

                </div>

                <form method="get"
                      action="<%= esc(ctx) %>/student/learning-suggestion"
                      class="ls-career-form">

                    <label for="learningCareer">
                        Change career
                    </label>

                    <select id="learningCareer"
                            name="careerId"
                            onchange="this.form.submit()"
                            required>

                        <option value="">Select a career</option>

                        <% for (Map<String, Object> option : careerOptions) {

                            long optionId =
                                ((Number) option.get("id")).longValue();

                            String optionName =
                                String.valueOf(option.get("name"));

                        %>

                            <option value="<%= optionId %>"
                                <%= selectedCareerId != null
                                    && selectedCareerId.longValue() == optionId
                                    ? "selected" : "" %>>

                                <%= esc(optionName) %>

                            </option>

                        <% } %>

                    </select>

                </form>

            </section>
            


            <!-- PAGE CONTENT -->

            <% if (learningMessage != null) { %>

                <section class="ls-panel">

                    <h3>
                        <i class="bi bi-info-circle"></i>
                        Learning suggestions not available
                    </h3>

                    <p class="ls-muted">
                        <%= esc(learningMessage) %>
                    </p>

                    <p class="ls-muted">
                        Use the career selector above to choose
                        a different career.
                    </p>

                </section>

            <% } else if (report != null && !report.isComplete()) { %>

                <section class="ls-panel">

                    <h3>Complete your profile first</h3>

                    <p class="ls-muted">
                        The same information used in Career
                        Recommendations is required for reliable
                        learning suggestions:
                    </p>

                    <% for (String missing : report.getMissingInputs()) { %>

                        <p class="ls-muted">
                            <i class="bi bi-exclamation-circle"></i>
                            <%= esc(missing) %>
                        </p>

                    <% } %>

                    <div class="ls-actions">

                        <a class="ls-button"
                           href="<%= esc(ctx) %>/student/profile">
                            My Profile
                        </a>

                        <a class="ls-button secondary"
                           href="<%= esc(ctx) %>/user/detailsForm">
                            Career Details
                        </a>

                        <a class="ls-button secondary"
                           href="<%= esc(ctx) %>/student/assessment">
                            Skills Assessment
                        </a>

                    </div>

                </section>

            <% } else if (plan != null) { %>

<!-- DEVELOPMENT OVERVIEW -->


<section class="growth-overview">

    <div class="growth-overview-heading">
        <div>
            <span class="growth-small-label">YOUR DEVELOPMENT</span>
            <h3>Every step makes a difference!</h3>
            <p>Explore the areas that can help strengthen your career readiness.</p>
        </div>

        <div class="growth-overview-icon">
            <i class="bi bi-rocket-takeoff-fill"></i>
        </div>
    </div>

    <div class="growth-stat-grid">

        <div class="growth-stat purple-stat">
            <div class="growth-stat-icon">
                <i class="bi bi-bullseye"></i>
            </div>
            <div>
                <strong><%= plan.getAreaCount() %></strong>
                <span>Development areas</span>
            </div>
        </div>

        <div class="growth-stat mint-stat">
            <div class="growth-stat-icon">
                <i class="bi bi-collection-play-fill"></i>
            </div>
            <div>
                <strong><%= plan.getCuratedResourceCount() %></strong>
                <span>Learning resources</span>
            </div>
        </div>

        <div class="growth-stat peach-stat">
            <div class="growth-stat-icon">
                <i class="bi bi-graph-up-arrow"></i>
            </div>
            <div>
                <strong>
                    <%= plan.getSuitabilityPercent() == null
                        ? "—"
                        : String.format(Locale.US, "%.1f%%",
                            plan.getSuitabilityPercent()) %>
                </strong>
                <span>Career suitability</span>
            </div>
        </div>

    </div>

    <div class="growth-encouragement">
        <i class="bi bi-lightbulb-fill"></i>
        <span>
            Your learning suggestions are based on the competencies
            identified for your selected career. Start exploring
            resources at your own pace!
        </span>
    </div>

</section>


                <% if (!plan.isResourceCatalogAvailable()) { %>

                    <div class="ls-message"
                         style="margin-bottom:16px">

                        The learning resource catalogue could not
                        be loaded. Your development areas are
                        still shown below.

                    </div>

                <% } %>

                <% if (plan.getSuggestions().isEmpty()) { %>

                    <section class="ls-panel">

                        <h3>
                            <i class="bi bi-check-circle"></i>
                            No unlisted requirements found
                        </h3>

                        <p class="ls-muted">
                            All technical skills and tools evaluated
                            for this selected career are currently
                            listed in your profile. This does not
                            independently verify proficiency.
                        </p>

                        <a class="ls-button secondary"
                           href="<%= esc(ctx) %>/student/profile-analysis<%= careerQuery %>">

                            View Profile Analysis

                        </a>

                    </section>

                <% } else { %>

                    <!-- DEVELOPMENT AREAS -->

<div class="growth-section-heading">

    <div>
        <span class="growth-small-label">YOUR NEXT STEPS</span>
        <h3>Explore Your Development Goals</h3>
        <p>
            Focus on the skills and technologies that can help
            you grow towards your chosen career.
        </p>
    </div>

    <div class="growth-goal-count">
        <i class="bi bi-flag-fill"></i>
        <%= plan.getAreaCount() %> Goals
    </div>

</div>

                    <!-- FILTER AND SEARCH -->

                    <section class="ls-filter-bar"
                             aria-label="Filter learning resources">

                        <div class="ls-filter">

                            <label for="resourceTypeFilter">
                                Filter by resource type
                            </label>

                            <select id="resourceTypeFilter">

                                <option value="all">
                                    All resource types
                                </option>

                            </select>

                        </div>

                        <div class="ls-search-wrap">

                            <label for="resourceSearch"
                                   class="ls-muted"
                                   style="display:block;
                                          font-size:11px;
                                          font-weight:700;
                                          margin-bottom:6px">

                                Search resources or skills

                            </label>

                            <input class="ls-search"
                                   id="resourceSearch"
                                   type="search"
                                   placeholder="Search by title, skill or description...">

                        </div>

                        <div class="ls-filter-count"
                             id="resourceFilterCount"
                             aria-live="polite">

                            Showing all resources

                        </div>

                    </section>

                    
<!-- DEVELOPMENT GOALS -->

<div class="growth-goals">

<%
    int goalNo = 0;

    for (SkillSuggestion item : plan.getSuggestions()) {

        goalNo++;

        boolean isTool = item.getTypeLabel() != null &&
            item.getTypeLabel().toLowerCase(Locale.ROOT).contains("tool");

        String goalType = isTool ? "goal-tool" : "goal-technical";

        String goalIcon = isTool
            ? "bi-cloud-check-fill"
            : "bi-code-square";

        String goalId = "growth-goal-" + goalNo;
%>

    <article class="growth-goal <%= goalType %>"
             data-skill="<%= esc(item.getSkillName()).toLowerCase(Locale.ROOT) %>">

        <div class="growth-goal-main">

            <div class="growth-goal-number">
                <%= String.format(Locale.US, "%02d", goalNo) %>
            </div>

            <div class="growth-goal-icon">
                <i class="bi <%= goalIcon %>"></i>
            </div>

            <div class="growth-goal-content">

                <div class="growth-goal-category">
                    <i class="bi <%= isTool ? "bi-tools" : "bi-code-slash" %>"></i>
                    <%= esc(item.getTypeLabel()) %>
                </div>

                <h3><%= esc(item.getSkillName()) %></h3>

                <p>
                    Develop your competency in
                    <strong><%= esc(item.getSkillName()) %></strong>
                    to strengthen your preparation for
                    <strong><%= esc(selectedCareerName) %></strong>.
                </p>

                <div class="growth-goal-meta">
                    <span>
                        <i class="bi bi-book-half"></i>
                        <%= item.getResources().size() %> learning resources
                    </span>

                    <span>
                        <i class="bi bi-person-workspace"></i>
                        Self-development
                    </span>
                </div>

            </div>

            <div class="growth-goal-side">
                <span class="growth-goal-status">
                    <i class="bi bi-circle"></i>
                    Ready to explore
                </span>
            </div>

        </div>

        <details class="growth-details" id="<%= goalId %>">

            <summary class="growth-explore-button">
                <span>
                    <i class="bi bi-book-half"></i>
                    Explore Learning Resources
                </span>

                <i class="bi bi-chevron-down growth-chevron"></i>
            </summary>

            <div class="growth-resource-area">

                <div class="growth-resource-heading">
                    <div>
                        <span>YOUR DEVELOPMENT FOCUS</span>
                        <h4><%= esc(item.getSkillName()) %></h4>
                    </div>

                    <div class="growth-resource-heading-icon">
                        <i class="bi bi-lightbulb-fill"></i>
                    </div>
                </div>

                <p class="growth-resource-intro">
                    Explore these curated materials to improve your
                    understanding and develop this competency.
                </p>

                <% if (item.getResources().isEmpty()) { %>

                    <div class="growth-no-resource">
                        <i class="bi bi-info-circle"></i>
                        No learning resources are currently available
                        for this development area.
                    </div>

                <% } else {

                    int resourceNo = 0;

                    for (Resource resource : item.getResources()) {

                        resourceNo++;

                        String resourceType = resource.getType() == null
                            ? "Other" : resource.getType();

                        String lowerType =
                            resourceType.toLowerCase(Locale.ROOT);

                        String resourceIcon =
                            lowerType.contains("video") ? "bi-play-btn-fill"
                            : lowerType.contains("course") ? "bi-mortarboard-fill"
                            : lowerType.contains("book") ? "bi-book-half"
                            : lowerType.contains("tutorial") ? "bi-easel-fill"
                            : "bi-file-earmark-text-fill";

                        String resourceSearch =
                            ((resource.getTitle() == null ? "" : resource.getTitle()) + " " +
                             resourceType + " " +
                             (resource.getDescription() == null ? "" : resource.getDescription()) + " " +
                             (item.getSkillName() == null ? "" : item.getSkillName()))
                             .toLowerCase(Locale.ROOT);

                        String safeUrl = null;

                        try {
                            String rawUrl = resource.getUrl();

                            if (rawUrl != null && !rawUrl.isBlank()) {
                                java.net.URI uri =
                                    java.net.URI.create(rawUrl.trim());

                                if ("https".equalsIgnoreCase(uri.getScheme()) ||
                                    "http".equalsIgnoreCase(uri.getScheme())) {
                                    safeUrl = uri.toASCIIString();
                                }
                            }
                        } catch (IllegalArgumentException ex) {
                            safeUrl = null;
                        }

                %>

                <div class="growth-resource-card"
                     data-type="<%= esc(resourceType.toLowerCase(Locale.ROOT)) %>"
                     data-search="<%= esc(resourceSearch) %>">

                    <div class="growth-resource-index">
                        <%= String.format(Locale.US, "%02d", resourceNo) %>
                    </div>

                    <div class="growth-resource-icon">
                        <i class="bi <%= resourceIcon %>"></i>
                    </div>

                    <div class="growth-resource-info">

                        <strong><%= esc(resource.getTitle()) %></strong>

                        <span><%= esc(resourceType) %></span>

                        <p><%= esc(resource.getDescription()) %></p>

                    </div>

                    <% if (safeUrl != null) { %>

                        <a class="growth-resource-link"
                           href="<%= esc(safeUrl) %>"
                           target="_blank"
                           rel="noopener noreferrer">

                            Explore
                            <i class="bi bi-arrow-up-right"></i>

                        </a>

                    <% } %>

                </div>

                <% } } %>

                <div class="growth-resource-footer">
                    <i class="bi bi-stars"></i>
                    <span>
                        Consistent learning and practice can help you
                        build confidence in this area.
                    </span>
                </div>

            </div>

        </details>

    </article>

<% } %>

<% } %>

</div>

                <!-- NEXT STEPS -->

                <section class="ls-panel">

                    <h3>Your next steps</h3>

                    <p class="ls-muted">

                        Explore the relevant skills, record new
                        competencies when you have gained them,
                        and revisit your career suitability and
                        Profile Analysis.

                    </p>

                    <div class="ls-actions">

                        <a class="ls-button"
                           href="<%= esc(ctx) %>/user/detailsForm">

                            <i class="bi bi-pencil-square"></i>
                            Update Career Details

                        </a>

                        <a class="ls-button secondary"
                           href="<%= esc(ctx) %>/student/profile-analysis<%= careerQuery %>">

                            <i class="bi bi-bar-chart"></i>
                            Profile Analysis

                        </a>

                    </div>

                    <p class="ls-note">

                        Suggestions are guidance, not course
                        enrollment, proof of skill proficiency,
                        or a hiring prediction. Only active learning
                        resources entered in the system are linked.

                    </p>

                </section>

            <% } else { %>

                <section class="ls-panel">

                    <p class="ls-muted">
                        Select a career above to view your
                        learning suggestions.
                    </p>

                </section>

            <% } %>

        </div>

    </main>

</div>

<!-- FILTER AND SEARCH SCRIPT -->

<script>
(function () {

    const toggle = document.getElementById('sidebarToggle');
    const dashboard = document.querySelector('.student-dashboard');

    if (toggle && dashboard) {
        toggle.addEventListener('click', function () {
            dashboard.classList.toggle('sidebar-collapsed');
        });
    }

    const typeFilter = document.getElementById('resourceTypeFilter');
    const searchInput = document.getElementById('resourceSearch');
    const countLabel = document.getElementById('resourceFilterCount');

    const resourceCards = Array.from(
        document.querySelectorAll('.growth-resource-card')
    );

    const goalCards = Array.from(
        document.querySelectorAll('.growth-goal')
    );

    if (!typeFilter || !searchInput || !countLabel) return;

    const types = [...new Set(
        resourceCards.map(card => card.dataset.type).filter(Boolean)
    )].sort();

    types.forEach(type => {
        const option = document.createElement('option');
        option.value = type;
        option.textContent = type.replace(/\\b\\w/g,
            letter => letter.toUpperCase());
        typeFilter.appendChild(option);
    });

    function applyFilters() {
        const selectedType = typeFilter.value;
        const query = searchInput.value.trim().toLowerCase();
        let visibleResources = 0;

        resourceCards.forEach(card => {
            const typeMatches =
                selectedType === 'all' || card.dataset.type === selectedType;

            const searchMatches =
                !query || (card.dataset.search || '').includes(query);

            const visible = typeMatches && searchMatches;
            card.classList.toggle('ls-hidden', !visible);

            if (visible) visibleResources++;
        });

        goalCards.forEach(goal => {
            const resources = Array.from(
                goal.querySelectorAll('.growth-resource-card')
            );

            const hasResources = resources.length > 0;
            const hasVisibleResources = resources.some(
                card => !card.classList.contains('ls-hidden')
            );

            const skillMatches =
                !query ||
                (goal.dataset.skill || '').includes(query) ||
                resources.some(card =>
                    (card.dataset.search || '').includes(query)
                );

            const showGoal = hasResources
                ? hasVisibleResources && skillMatches
                : selectedType === 'all' && skillMatches;

            goal.classList.toggle('ls-hidden', !showGoal);
        });

        countLabel.textContent =
            'Showing ' + visibleResources +
            ' of ' + resourceCards.length + ' resources';
    }

    typeFilter.addEventListener('change', applyFilters);
    searchInput.addEventListener('input', applyFilters);
    applyFilters();

})();
</script>

</body>
</html>
